package com.ritense.valtimoplugins.pivadapter.client

import com.ritense.valtimoplugins.mtlssslcontext.MTlsSslContext
import com.ritense.valtimoplugins.pivadapter.client.HttpClientHelper
import com.rotterdam.pivadapter.apis.StatusApi
import com.rotterdam.pivadapter.apis.UittrekselApi
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter
import org.springframework.web.client.RestClient
import tools.jackson.databind.ObjectMapper
import tools.jackson.databind.json.JsonMapper

class EsbClient {
    fun createRestClient(
        objectMapper: ObjectMapper,
        baseUrl: String,
        authenticationEnabled: Boolean = false,
        mTlsSslContext: MTlsSslContext?,
    ): RestClient {
        logger.debug { "Creating ESB client" }
        return when {
            authenticationEnabled -> {
                require(mTlsSslContext != null)
                HttpClientHelper.createSecureHttpClient(mTlsSslContext).also {
                    logger.debug { "Using secure HttpClient with Client Certificate authentication" }
                }
            }

            else -> {
                HttpClientHelper.createDefaultHttpClient().also {
                    logger.debug { "Using default HttpClient" }
                }
            }
        }.let { httpClient ->
            RestClient
                .builder()
                .messageConverters { converters ->
                    // remove the default Jackson converter(s)
                    converters.removeIf { it is JacksonJsonHttpMessageConverter }
                    // add Jackson converter with specified object mapper
                    converters.add(
                        JacksonJsonHttpMessageConverter(objectMapper as JsonMapper),
                    )
                }.baseUrl(baseUrl)
                .requestFactory(HttpComponentsClientHttpRequestFactory(httpClient))
                .build()
                .also {
                    logger.debug { "Created ESB client using RestClient" }
                }
        }
    }

    fun uittrekselAanvraag(restClient: RestClient) = UittrekselApi(restClient)

    fun status(restClient: RestClient) = StatusApi(restClient)

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}
