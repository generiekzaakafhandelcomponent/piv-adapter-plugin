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

import {PluginSpecification} from "@valtimo/plugin";
import {ConfigurationComponent} from "./components/configuration/configuration.component";
import {PivAdapterAanvraagComponent} from "./components/piv-uittreksel-aanvraag/piv-adapter-aanvraag.component";
import {PIV_ADAPTER_PLUGIN_LOGO_BASE64} from "./assets";

const pivAdapterPluginSpecification: PluginSpecification = {
  pluginId: "piv-adapter",
  pluginConfigurationComponent: ConfigurationComponent,
  pluginLogoBase64: PIV_ADAPTER_PLUGIN_LOGO_BASE64,
  functionConfigurationComponents: {
    "piv-uittreksel-aanvraag": PivAdapterAanvraagComponent,
  },
  pluginTranslations: {
    nl: {
      title: "PIV Adapter Plugin",
      description: "Stuurt verzoeken om uittreksels naar PIV.",
      configurationTitle: "Configuratienaam",
      pivAdapterBaseUrl: "PIV Adapter basis-URL",
      authenticationEnabled: "Authenticatie ingeschakeld",
      authenticationEnabledJa: "Ja",
      authenticationEnabledNee: "Nee",
      tokenBaseUrl: "Token basis-URL",
      tokenBaseUrlTooltip: "De basis-URL van de Entra ID-tenant, bijvoorbeeld https://login.microsoftonline.com.",
      tenantUuid: "Tenant-UUID",
      tokenClientId: "Client-ID",
      tokenSecret: "Client secret",
      hipName: "HIP-naam",
      hipNameTooltip: "De naam van de Entra ID-app-registratie die de Rotterdam API ontsluit.",
      "piv-uittreksel-aanvraag": "Uittreksel aanvragen",
      "piv-status": "PIV Adapter status opvragen",
      uittrekselAanvraagDescription:
        "Stuurt een verzoek om 1 of meer uittreksels aan te vragen naar PIV. Tekstvelden mogen ook een waarde-expressie bevatten, bijvoorbeeld doc:/aanvrager/bsn of pv:zaakId.",
      zaakId: "Zaak-ID",
      zaakIdTooltip: "Het zaaknummer waaronder de aanvraag bij PIV bekend is. Maximaal 50 tekens.",
      datumAanvraag: "Datum aanvraag",
      datumAanvraagTooltip: "De datum van de aanvraag in het formaat jjjj-mm-dd.",
      aanvraaggegevens: "Aangevraagde uittreksels",
      aanvraaggegevensTooltip: "Minimaal 1 en maximaal 99 uittreksels per aanvraag.",
      addUittreksel: "Uittreksel toevoegen",
      burgerservicenummer: "Burgerservicenummer",
      uittrekselcode: "Uittrekselcode",
      uittrekselcodeTooltip: "De code van het gevraagde uittreksel, 1 tot 3 cijfers.",
      indicatieGratis: "Gratis",
      indicatieGratisTooltip: "Geeft aan of het uittreksel gratis verstrekt wordt.",
      indicatieGratisJa: "Ja",
      indicatieGratisNee: "Nee",
      indicatieGratisInputType: "Invoertype gratis-indicatie",
      indicatieGratisInputTypeSelection: "Selectie",
      indicatieGratisInputTypeText: "Tekst",
      emailadres: "E-mailadres",
      telefoonnummerPrive: "Telefoonnummer privé",
      telefoonnummerWerk: "Telefoonnummer werk",
      telefoonnummerMobiel: "Telefoonnummer mobiel",
      resultProcessVariable: "Resultaat procesvariabele",
      resultProcessVariableTooltip:
        "De naam van de procesvariabele waarin de HTTP-statuscode van de aanvraag wordt opgeslagen. Standaard: uittrekselAanvraagStatus.",
    },
    en: {
      title: "PIV Adapter Plugin",
      description: "Sends requests for uittreksels to PIV.",
      configurationTitle: "Configuration Name",
      pivAdapterBaseUrl: "PIV Adapter base URL",
      authenticationEnabled: "Authentication enabled",
      authenticationEnabledJa: "Yes",
      authenticationEnabledNee: "No",
      tokenBaseUrl: "Token base URL",
      tokenBaseUrlTooltip: "Base URL of the Entra ID tenant, for example https://login.microsoftonline.com.",
      tenantUuid: "Tenant UUID",
      tokenClientId: "Client ID",
      tokenSecret: "Client secret",
      hipName: "HIP name",
      hipNameTooltip: "Name of the Entra ID app registration that exposes the Rotterdam API.",
      "piv-uittreksel-aanvraag": "Request uittreksel",
      "piv-status": "Request PIV Adapter status",
      uittrekselAanvraagDescription:
        "Sends a request for one or more uittreksels to PIV. Text fields may also contain a value expression, for example doc:/aanvrager/bsn or pv:zaakId.",
      zaakId: "Case ID",
      zaakIdTooltip: "The case number the request is known by at PIV. At most 50 characters.",
      datumAanvraag: "Request date",
      datumAanvraagTooltip: "The date of the request, in yyyy-mm-dd format.",
      aanvraaggegevens: "Requested uittreksels",
      aanvraaggegevensTooltip: "At least 1 and at most 99 uittreksels per request.",
      addUittreksel: "Add uittreksel",
      burgerservicenummer: "Burgerservicenummer",
      uittrekselcode: "Uittreksel code",
      uittrekselcodeTooltip: "The code of the requested uittreksel, 1 to 3 digits.",
      indicatieGratis: "Free of charge",
      indicatieGratisTooltip: "Indicates whether the uittreksel is provided free of charge.",
      indicatieGratisJa: "Yes",
      indicatieGratisNee: "No",
      indicatieGratisInputType: "Free of charge input type",
      indicatieGratisInputTypeSelection: "Selection",
      indicatieGratisInputTypeText: "Text",
      emailadres: "Email address",
      telefoonnummerPrive: "Phone number (home)",
      telefoonnummerWerk: "Phone number (work)",
      telefoonnummerMobiel: "Phone number (mobile)",
      resultProcessVariable: "Result process variable",
      resultProcessVariableTooltip:
        "Name of the process variable the request's HTTP status code is stored in. Defaults to uittrekselAanvraagStatus.",
    },
  },
};

export {pivAdapterPluginSpecification};
