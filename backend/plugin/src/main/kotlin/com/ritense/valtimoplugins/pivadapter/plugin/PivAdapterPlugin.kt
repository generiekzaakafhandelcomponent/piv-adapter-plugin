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
import com.fasterxml.jackson.databind.ObjectMapper
import com.ritense.plugin.annotation.Plugin
import com.ritense.plugin.annotation.PluginAction
import com.ritense.plugin.annotation.PluginActionProperty
import com.ritense.plugin.annotation.PluginProperty
import com.ritense.processlink.domain.ActivityTypeWithEventName.SERVICE_TASK_START
import com.ritense.valtimoplugins.mtlssslcontext.MTlsSslContext
import com.ritense.valtimoplugins.pivadapter.client.PivAdapterService
import com.ritense.valtimoplugins.pivadapter.service.EsbClient
import com.rotterdam.pivadapter.models.Contactgegevens
import com.rotterdam.pivadapter.models.FunctieAdres
import com.rotterdam.pivadapter.models.Huisaanduiding
import com.rotterdam.pivadapter.models.Uittrekselaanvraag
import com.rotterdam.pivadapter.models.UittrekselaanvraagGegeven
import com.rotterdam.pivadapter.models.ZaakGegevens
import io.github.oshai.kotlinlogging.KotlinLogging
import org.operaton.bpm.engine.delegate.DelegateExecution
import org.springframework.web.client.RestClient
import java.net.URI
import java.time.LocalDate

private val logger = KotlinLogging.logger {}

private const val DEFAULT_STATUS_PROCESS_VARIABLE = "pivAdapterStatus"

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
    private val pivAdapterService: PivAdapterService,
    private val esbClient: EsbClient,
    private val objectMapper: ObjectMapper,
    ) {
    /**
     * Base URL of the PIV Adapter API, including the servlet path of the specification,
     * for example https://piv.example.nl/esuite/pivadapter
     */
    @PluginProperty(key = "baseUrl", secret = false, required = true)
    internal lateinit var baseUrl: URI

    @PluginProperty(key = "mTlsSslContextConfiguration", secret = false, required = true)
    private lateinit var mTlsSslContextConfiguration: MTlsSslContext

    @PluginProperty(key = "authenticationEnabled", secret = false, required = true)
    internal var authenticationEnabled: String = "true"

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
        @PluginActionProperty zaakId: String,
        @PluginActionProperty datumAanvraag: LocalDate,
        @PluginActionProperty aanvraaggegevens: List<UittrekselaanvraagGegeven>,
        @PluginActionProperty emailadres: String,
        @PluginActionProperty telefoonnummerPrive: String,
        @PluginActionProperty telefoonnummerWerk: String?,
        @PluginActionProperty telefoonnummerMobiel: String?,
    ) {
        logger.debug { "Sending uittrekselAanvraag for zaak $zaakId with ${aanvraaggegevens.size} uittreksel(s)" }

        pivAdapterService.uittrekselAanvraag(
            baseUrl = baseUrl.toString(),
            aanvraag =
                Uittrekselaanvraag(
                    zaakgegevens = zaakGegevens(zaakId, datumAanvraag),
                    aanvraaggegevens = aanvraaggegevens,
                    contactgegevens =
                        contactgegevens(
                            emailadres,
                            telefoonnummerPrive,
                            telefoonnummerWerk,
                            telefoonnummerMobiel,
                        ),
                ),
        )
    }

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
        val status = pivAdapterService.status(baseUrl = baseUrl.toString())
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
        objectMapper.copy().setDefaultPropertyInclusion(JsonInclude.Include.NON_ABSENT)

    private fun restClient(): RestClient =
        esbClient.createRestClient(
            objectMapper = objectMapperWithNonAbsentInclusion(objectMapper),
            baseUrl = baseUrl.toString(),
            authenticationEnabled = authenticationEnabled.toBoolean(),
            mTlsSslContext = mTlsSslContextConfiguration,
        )

}
