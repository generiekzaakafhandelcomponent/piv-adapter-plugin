package com.ritense.valtimoplugins.pivadapter.client

import com.ritense.valtimoplugins.mtlssslcontext.MTlsSslContext
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient
import org.apache.hc.client5.http.impl.classic.HttpClients
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactoryBuilder

object HttpClientHelper {

    fun createDefaultHttpClient(): CloseableHttpClient = HttpClients.createDefault()

    fun createSecureHttpClient(mTlsSslContext: MTlsSslContext): CloseableHttpClient =
        mTlsSslContext.createSslContext().let { sslContext ->
            PoolingHttpClientConnectionManagerBuilder
                .create()
                .setSSLSocketFactory(
                    SSLConnectionSocketFactoryBuilder
                        .create()
                        .setSslContext(sslContext)
                        .build(),
                ).build()
                .let { connectionManager ->
                    HttpClients
                        .custom()
                        .setConnectionManager(connectionManager)
                        .build()
                }
        }
}
