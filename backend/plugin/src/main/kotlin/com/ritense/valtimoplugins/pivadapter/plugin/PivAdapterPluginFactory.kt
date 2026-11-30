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

import com.fasterxml.jackson.databind.ObjectMapper
import com.ritense.plugin.PluginFactory
import com.ritense.plugin.service.PluginService
import com.ritense.valtimo.contract.annotation.SkipComponentScan
import com.ritense.valtimoplugins.pivadapter.client.PivAdapterService
import com.ritense.valtimoplugins.pivadapter.service.EsbClient
import org.springframework.stereotype.Component

/**
 * Factory class to create instances of the PivAdapterPlugin.
 * This is required for the plugin framework to instantiate the plugin.
 */
class PivAdapterPluginFactory(
    pluginService: PluginService,
    private val pivAdapterService: PivAdapterService,
    private val esbClient: EsbClient,
    private val objectMapper: ObjectMapper,

    ) : PluginFactory<PivAdapterPlugin>(pluginService) {
    override fun create(): PivAdapterPlugin = PivAdapterPlugin(
        pivAdapterService, esbClient, objectMapper)
}
