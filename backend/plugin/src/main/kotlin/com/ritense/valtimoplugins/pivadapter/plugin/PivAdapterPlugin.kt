/*
 * Copyright 2026 Ritense BV, the Netherlands.
 *
 * Licensed under EUPL, Version 1.2 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.ritense.valtimoplugins.pivadapter.plugin

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.ritense.plugin.annotation.Plugin
import com.ritense.plugin.annotation.PluginAction
import com.ritense.plugin.annotation.PluginActionProperty
import com.ritense.plugin.annotation.PluginProperty
import com.ritense.plugin.domain.PluginConfigurationId
import com.ritense.plugin.service.PluginService
import com.ritense.processlink.domain.ActivityTypeWithEventName.SERVICE_TASK_START
import com.ritense.valtimo.contract.json.rebuildWith
import com.ritense.valtimoplugins.mtlssslcontext.MTlsSslContext
import com.ritense.valtimoplugins.pivadapter.client.PivAdapterEsbClient
import com.ritense.valueresolver.ValueResolverService
import com.rotterdam.pivadapter.models.Contactgegevens
import com.rotterdam.pivadapter.models.Uittrekselaanvraag
import com.rotterdam.pivadapter.models.UittrekselaanvraagGegeven
import com.rotterdam.pivadapter.models.ZaakGegevens
import io.github.oshai.kotlinlogging.KotlinLogging
import org.operaton.bpm.engine.delegate.DelegateExecution
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.web.client.RestClient
import tools.jackson.databind.ObjectMapper
import java.net.URI
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

private data class TokenResponse(
    @JsonProperty("token_type") val tokenType: String,
    @JsonProperty("expires_in") val expiresIn: Long,
    @JsonProperty("access_token") val accessToken: String,
)

private data class CachedToken(
    val accessToken: String,
    val expiresAt: Instant,
)

/**
 * One configured uittreksel line as bound from the action's stored configuration. Unlike the
 * generated [UittrekselaanvraagGegeven] sent to PIV, [indicatieGratis] is kept as a String here so
 * it can also hold a pv:/doc:/case: placeholder, resolved via [PivAdapterPlugin.resolveValuesFor].
 */
data class AanvraagGegevenConfig(
    val burgerservicenummer: String,
    val uittrekselcode: String,
    val indicatieGratis: String? = null,
)

/**
 * Plugin exposing the PIV Adapter API, which is used to send requests for uittreksels to PIV.
 * Note that the key in the @Plugin annotation must be unique, and
 * should be equal to the pluginId in the plugin's frontend configuration.
 */
@Plugin(
    key = "piv-adapter",
    title = "PIV Adapter Plugin",
    description = "Stuurt verzoeken om uittreksels naar PIV.",
)
open class PivAdapterPlugin(
    private val pivAdapterEsbClient: PivAdapterEsbClient,
    private val valueResolverService: ValueResolverService,
    private val objectMapper: ObjectMapper,
    private val pluginService: PluginService,
) {
    /**
     * Base URL of the PIV Adapter API, including the servlet path of the specification,
     * for example https://piv.example.nl/esuite/pivadapter
     */
    @PluginProperty(key = "pivAdapterBaseUrl", secret = false, required = true)
    internal lateinit var pivAdapterBaseUrl: URI

    /**
     * ID of the mTLS SSLContext plugin instance used to build a client-certificate-authenticated
     * HTTP client. Only required when [authenticationEnabled] is `"true"`. Kept as the raw
     * configuration ID (rather than typing this field as [MTlsSslContext] directly) because the
     * plugin framework's property validation unconditionally parses a `@PluginCategory`-typed
     * property's value as a UUID, even when `required = false`, which breaks an empty/absent value.
     */
    @PluginProperty(key = "mTlsSslContextConfiguration", secret = false, required = false)
    private var mTlsSslContextConfiguration: String? = null

    @PluginProperty(key = "authenticationEnabled", secret = false, required = true)
    internal var authenticationEnabled: String = "true"

    /**
     * Base URL of the Entra ID (Azure AD) tenant's token endpoint, e.g.
     * https://login.microsoftonline.com. The tenant and token path are appended in code, so this
     * can be swapped out for a stub server's base URL in tests.
     */
    @PluginProperty(key = "tokenBaseUrl", secret = false, required = true)
    internal lateinit var tokenBaseUrl: URI

    @PluginProperty(key = "tenantUuid", secret = false, required = true)
    internal lateinit var tenantUuid: String

    @PluginProperty(key = "tokenClientId", secret = false, required = true)
    internal lateinit var tokenClientId: String

    @PluginProperty(key = "tokenSecret", secret = true, required = true)
    internal lateinit var tokenSecret: String

    /**
     * Identifier of the Entra ID app registration ("HIP") that exposes the Rotterdam API. Used to
     * build the requested scope: api://{hipName}/.default.
     */
    @PluginProperty(key = "hipName", secret = false, required = true)
    internal lateinit var hipName: String

    private var cachedToken: CachedToken? = null

    /**
     * Requests one or more uittreksels at PIV. Maps to POST /v1/uittrekselAanvraag.
     */
    @PluginAction(
        key = "piv-uittreksel-aanvraag",
        title = "Uittreksel aanvragen",
        description = "Stuurt een verzoek om 1 of meer uittreksels aan te vragen naar PIV.",
        activityTypes = [SERVICE_TASK_START],
    )
    open fun uittrekselAanvraag(
        execution: DelegateExecution,
        @PluginActionProperty zaakId: String,
        @PluginActionProperty datumAanvraag: LocalDate,
        @PluginActionProperty aanvraaggegevens: List<AanvraagGegevenConfig>,
        @PluginActionProperty emailadres: String,
        @PluginActionProperty telefoonnummerPrive: String,
        @PluginActionProperty telefoonnummerWerk: String?,
        @PluginActionProperty telefoonnummerMobiel: String?,
        @PluginActionProperty resultProcessVariable: String?,
    ) {
        logger.debug { "Sending uittrekselAanvraag for zaak $zaakId with ${aanvraaggegevens.size} uittreksel(s)" }

        val resolvedValues =
            resolveValuesFor(
                execution,
                mapOf(
                    ZAAK_ID to zaakId,
                    EMAIL_ADRES to emailadres,
                    TELEFOONNUMMER_PRIVE to telefoonnummerPrive,
                    TELEFOONNUMMER_WERK to telefoonnummerWerk,
                    TELEFOONNUMMER_MOBIEL to telefoonnummerMobiel,
                ) +
                    aanvraaggegevens.flatMapIndexed { index, gegeven ->
                        listOfNotNull(
                            aanvraagGegevenKey(index, BURGERSERVICENUMMER) to gegeven.burgerservicenummer,
                            aanvraagGegevenKey(index, UITTREKSELCODE) to gegeven.uittrekselcode,
                            gegeven.indicatieGratis?.let { aanvraagGegevenKey(index, INDICATIE_GRATIS) to it },
                        )
                    },
            ).also {
                logger.debug { "Resolved line values: $it" }
            }

        val resolvedAanvraaggegevens =
            aanvraaggegevens.mapIndexed { index, gegeven ->
                UittrekselaanvraagGegeven(
                    burgerservicenummer = resolvedValues[aanvraagGegevenKey(index, BURGERSERVICENUMMER)] as String,
                    uittrekselcode = resolvedValues[aanvraagGegevenKey(index, UITTREKSELCODE)] as String,
                    indicatieGratis = resolvedValues[aanvraagGegevenKey(index, INDICATIE_GRATIS)].asBoolean(),
                )
            }

        val aanvraag =
            Uittrekselaanvraag(
                zaakgegevens = zaakGegevens(resolvedValues[ZAAK_ID] as String, datumAanvraag),
                aanvraaggegevens = resolvedAanvraaggegevens,
                contactgegevens =
                    contactgegevens(
                        resolvedValues[EMAIL_ADRES] as String,
                        resolvedValues[TELEFOONNUMMER_PRIVE] as String,
                        resolvedValues[TELEFOONNUMMER_WERK] as String?,
                        resolvedValues[TELEFOONNUMMER_MOBIEL] as String?,
                    ),
            )
        val response = pivAdapterEsbClient.uittrekselAanvraag(restClient()).uittrekselAanvraagWithHttpInfo(aanvraag)
        logger.debug { "uittrekselAanvraag: Response code: " + response.statusCode }

        execution.setVariable(
            resultProcessVariable ?: DEFAULT_UITTREKSEL_AANVRAAG_PROCESS_VARIABLE,
            response.statusCode.value(),
        )
    }

    private fun aanvraagGegevenKey(
        index: Int,
        field: String,
    ) = "$AANVRAAGGEGEVENS.$index.$field"

    /**
     * Checks whether the PIV Adapter endpoint is reachable and stores the reported application and
     * version as a process variable. Maps to GET /v1/status.
     */
    @PluginAction(
        key = "piv-status",
        title = "PIV Adapter status opvragen",
        description = "Test of de verbinding met het PIV Adapter endpoint in orde is.",
        activityTypes = [SERVICE_TASK_START],
    )
    open fun status(
        execution: DelegateExecution,
        @PluginActionProperty resultProcessVariable: String?,
    ) {
        val status = pivAdapterEsbClient.status(restClient()).status()
        logger.debug { "PIV Adapter status: application ${status.application}, version ${status.version}" }

        execution.setVariable(
            resultProcessVariable ?: DEFAULT_STATUS_PROCESS_VARIABLE,
            mapOf(
                "application" to status.application,
                "version" to status.version,
            ),
        )
    }

    private fun zaakGegevens(
        zaakId: String,
        datumAanvraag: LocalDate,
    ) = ZaakGegevens(
        zaakID = zaakId,
        datumAanvraag = datumAanvraag,
    )

    private fun contactgegevens(
        emailadres: String,
        telefoonnummerPrive: String,
        telefoonnummerWerk: String?,
        telefoonnummerMobiel: String?,
    ) = Contactgegevens(
        emailadres = emailadres,
        telefoonnummerPrive = telefoonnummerPrive,
        telefoonnummerWerk = telefoonnummerWerk,
        telefoonnummerMobiel = telefoonnummerMobiel,
    )

    private fun objectMapperWithNonAbsentInclusion(objectMapper: ObjectMapper): ObjectMapper =
        objectMapper.rebuildWith {
            changeDefaultPropertyInclusion {
                JsonInclude.Value.construct(JsonInclude.Include.NON_ABSENT, JsonInclude.Include.NON_ABSENT)
            }
        }

    private fun restClient(): RestClient =
        pivAdapterEsbClient
            .createRestClient(
                objectMapper = objectMapperWithNonAbsentInclusion(objectMapper),
                baseUrl = pivAdapterBaseUrl.toString(),
                authenticationEnabled = authenticationEnabled.toBoolean(),
                mTlsSslContext = resolveMTlsSslContext(),
            ).mutate()
            .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer ${fetchAccessToken()}")
            .build()

    /**
     * Resolves the configured mTLS SSLContext plugin instance, if any. Only looked up when mTLS is
     * actually enabled, since the property is optional and may not be configured otherwise.
     */
    private fun resolveMTlsSslContext(): MTlsSslContext? {
        if (!authenticationEnabled.toBoolean()) {
            return null
        }
        val configurationId =
            mTlsSslContextConfiguration?.takeIf { it.isNotBlank() }
                ?: error("mTlsSslContextConfiguration is required when authenticationEnabled is \"true\"")
        return pluginService.createInstance(PluginConfigurationId.existingId(UUID.fromString(configurationId)))
            as MTlsSslContext
    }

    /**
     * Fetches an access token for the Rotterdam API using the OAuth2 client-credentials grant
     * against Entra ID, via a RestClient scoped to the token endpoint only (separate from the
     * RestClient used to call the actual API). The token is cached until shortly before it expires.
     */
    private fun fetchAccessToken(): String {
        cachedToken?.let { token ->
            if (token.expiresAt.isAfter(Instant.now())) {
                return token.accessToken
            }
        }

        logger.debug { "Fetching new access token from $tokenBaseUrl" }

        val formBody =
            listOf(
                "grant_type" to "client_credentials",
                "client_id" to tokenClientId,
                "client_secret" to tokenSecret,
                "scope" to "api://$hipName/.default",
            ).joinToString("&") { (key, value) -> "$key=${URLEncoder.encode(value, StandardCharsets.UTF_8)}" }

        val tokenRestClient =
            pivAdapterEsbClient.createRestClient(
                objectMapper = objectMapper,
                baseUrl = tokenBaseUrl.toString(),
                authenticationEnabled = false,
                mTlsSslContext = null,
            )

        val tokenResponse =
            tokenRestClient
                .post()
                .uri("/{tenantUuid}/oauth2/v2.0/token", tenantUuid)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(formBody)
                .retrieve()
                .body(TokenResponse::class.java)
                ?: error("No response body received from token endpoint $tokenBaseUrl")

        val expiresAt = Instant.now().plusSeconds(tokenResponse.expiresIn).minusSeconds(TOKEN_EXPIRY_BUFFER_SECONDS)
        cachedToken = CachedToken(tokenResponse.accessToken, expiresAt)
        return tokenResponse.accessToken
    }

    /**
     * Converts a resolved indicatieGratis value to a Boolean. The resolver may hand back a native
     * Boolean (e.g. from a document's boolean field) or a String (e.g. a process variable, or the
     * literal "true"/"false" configured directly on the action).
     */
    private fun Any?.asBoolean(): Boolean? =
        when (this) {
            is Boolean -> this
            is String -> this.toBooleanStrictOrNull()
            else -> null
        }

    private fun isResolvableValue(value: String): Boolean =
        value.isNotBlank() &&
            (
                value.startsWith("case:") ||
                    value.startsWith("doc:") ||
                    value.startsWith("pv:")
            )

    fun resolveValuesFor(
        execution: DelegateExecution,
        params: Map<String, Any?>,
    ): Map<String, Any?> {
        val resolvedValues =
            params
                .filter {
                    if (it.value is String) {
                        isResolvableValue(it.value as String)
                    } else {
                        false
                    }
                }.let { filteredParams ->
                    logger.debug { "Trying to resolve values for: $filteredParams" }
                    valueResolverService
                        .resolveValues(
                            execution.processInstanceId,
                            execution,
                            filteredParams.map { it.value as String },
                        ).let { resolvedValues ->
                            logger.debug { "Resolved values: $resolvedValues" }
                            filteredParams.toMutableMap().apply {
                                this.entries.forEach { (key, value) ->
                                    this.put(key, resolvedValues[value])
                                }
                            }
                        }
                }
        return params.toMutableMap().apply {
            this.putAll(resolvedValues)
            this.toMap()
        }
    }

    companion object {
        private val logger = KotlinLogging.logger {}

        private const val ZAAK_ID = "zaakId"
        private const val EMAIL_ADRES = "emailadres"
        private const val TELEFOONNUMMER_PRIVE = "telefoonnummerPrive"
        private const val TELEFOONNUMMER_WERK = "telefoonnummerWerk"
        private const val TELEFOONNUMMER_MOBIEL = "telefoonnummerMobiel"
        private const val AANVRAAGGEGEVENS = "aanvraaggegevens"
        private const val BURGERSERVICENUMMER = "burgerservicenummer"
        private const val UITTREKSELCODE = "uittrekselcode"
        private const val INDICATIE_GRATIS = "indicatieGratis"

        private const val DEFAULT_STATUS_PROCESS_VARIABLE = "pivAdapterStatus"
        private const val DEFAULT_UITTREKSEL_AANVRAAG_PROCESS_VARIABLE = "uittrekselAanvraagStatus"
        private const val TOKEN_EXPIRY_BUFFER_SECONDS = 30L
    }
}
