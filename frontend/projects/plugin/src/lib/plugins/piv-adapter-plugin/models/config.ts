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

import {FunctionConfigurationData, PluginConfigurationData} from "@valtimo/plugin";

interface PivAdapterPluginConfig extends PluginConfigurationData {
  pivAdapterBaseUrl: string;
  authenticationEnabled: string;
  mTlsSslContextConfiguration?: string;
  tokenBaseUrl: string;
  tenantUuid: string;
  tokenClientId: string;
  tokenSecret: string;
  hipName: string;
}

/**
 * A single uittreksel that is requested, as sent to the backend. indicatieGratis is a string
 * because the backend resolves it like any other placeholder-capable field ("true"/"false" or a
 * pv:/doc:/case: placeholder), rather than binding it directly as a boolean.
 */
interface UittrekselaanvraagGegeven {
  burgerservicenummer: string;
  uittrekselcode: string;
  indicatieGratis?: string;
}

/**
 * Action properties of the piv-uittreksel-aanvraag action, as stored on the process link.
 */
interface PivUittrekselAanvraagConfig extends FunctionConfigurationData {
  zaakId: string;
  datumAanvraag: string;
  aanvraaggegevens: Array<UittrekselaanvraagGegeven>;
  emailadres: string;
  telefoonnummerPrive: string;
  telefoonnummerWerk: string | null;
  telefoonnummerMobiel: string | null;
  resultProcessVariable: string | null;
}

/**
 * A single uittreksel row as produced by the form. Every input emits a string, so indicatieGratis
 * is a boolean-as-string here and is converted before the configuration is emitted.
 */
interface UittrekselaanvraagGegevenFormValue {
  burgerservicenummer?: string;
  uittrekselcode?: string;
  indicatieGratis?: string;
}

/**
 * Raw form value of the piv-uittreksel-aanvraag configuration form. Fields are optional because
 * the form emits before it has been filled in.
 */
interface PivUittrekselAanvraagFormValue {
  zaakId?: string;
  datumAanvraag?: string;
  aanvraaggegevens?: Array<UittrekselaanvraagGegevenFormValue>;
  emailadres?: string;
  telefoonnummerPrive?: string;
  telefoonnummerWerk?: string;
  telefoonnummerMobiel?: string;
  resultProcessVariable?: string;
}

/**
 * Which widget the "aangevraagde uittreksels" row form shows for indicatieGratis: a selection
 * (Ja/Nee) or a free text field for a value expression such as doc:/aanvraaggegevens/0/indicatieGratis.
 */
type IndicatieGratisInputType = "selection" | "text";

export {
  IndicatieGratisInputType,
  PivAdapterPluginConfig,
  PivUittrekselAanvraagConfig,
  PivUittrekselAanvraagFormValue,
  UittrekselaanvraagGegeven,
  UittrekselaanvraagGegevenFormValue,
};
