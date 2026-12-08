# Plugin Documentation

## Overview

This plugin exposes the PIV Adapter API, a REST interface for sending requests for uittreksels to PIV, and
for checking that the endpoint is reachable. Outgoing requests are authenticated with an mTLS client
certificate and/or an OAuth2 client-credentials bearer token against Entra ID (Azure AD), depending on
configuration.

## Dependencies

### Backend

```kotlin
dependencies {
    implementation("com.ritense.valtimoplugins:piv-adapter:1.1.2")
}
```

### Frontend

```json
{
  "dependencies": {
    "@valtimo-plugins/piv-adapter": "1.1.2"
  }
}
```

In your `app.module.ts`:

```typescript
import {
    PivAdapterPluginModule, pivAdapterPluginSpecification,
} from '@valtimo-plugins/piv-adapter';

@NgModule({
    imports: [
        PivAdapterPluginModule,
    ],
    providers: [
        {
            provide: PLUGIN_TOKEN,
            useValue: [
                pivAdapterPluginSpecification,
            ]
        }
    ]
})
```

## Configuration

| Property                      | Type                        | Required | Secret | Description                                                                                                    |
|--------------------------------|------------------------------|----------|--------|------------------------------------------------------------------------------------------------------------------|
| `pivAdapterBaseUrl`            | string (URL)                | Yes      | No     | Base URL of the PIV Adapter API, including its servlet path, e.g. `https://piv.example.nl/esuite/pivadapter`     |
| `mTlsSslContextConfiguration`   | mTLS SSLContext plugin      | No       | No     | The mTLS SSLContext plugin instance used to build a client-certificate-authenticated HTTP client. Only required when `authenticationEnabled` is `"true"` |
| `authenticationEnabled`        | string (`"true"`/`"false"`) | Yes      | No     | Whether to use the mTLS client certificate HTTP client (`true`, default) or a plain HTTP client (`false`)        |
| `tokenBaseUrl`                 | string (URL)                | Yes      | No     | Base URL of the Entra ID tenant's token endpoint, e.g. `https://login.microsoftonline.com`                       |
| `tenantUuid`                   | string                      | Yes      | No     | The Entra ID tenant ID                                                                                            |
| `tokenClientId`                | string                      | Yes      | No     | OAuth2 client-credentials client ID                                                                               |
| `tokenSecret`                  | string                      | Yes      | Yes    | OAuth2 client-credentials client secret                                                                          |
| `hipName`                      | string                      | Yes      | No     | Name of the Entra ID app registration ("HIP") exposing the Rotterdam API; builds the requested scope `api://{hipName}/.default` |

Every outgoing request is sent with a `Bearer` access token fetched via the OAuth2 client-credentials grant
(`POST {tokenBaseUrl}/{tenantUuid}/oauth2/v2.0/token`). The token is cached in memory per plugin instance and
refreshed shortly before it expires, so it isn't fetched on every single request.

## Actions

Each action maps onto one endpoint of `piv-adapter-openapi.yaml`.

| Action key                | Endpoint                   | Description                               |
|----------------------------|------------------------------|--------------------------------------------|
| `piv-uittreksel-aanvraag`  | `POST /uittrekselAanvraag`  | Requests one or more uittreksels            |
| `piv-status`               | `GET /status`               | Checks whether the endpoint is reachable    |

The request payloads are configured field by field, so each value can be filled from a process variable or
the case document (`pv:` / `doc:` / `case:`). Unlike other plugins, values nested inside the
`aanvraaggegevens` list property are also placeholder-resolved, row by row, rather than treated as static
configuration.

Both actions accept an optional `resultProcessVariable` property:

- `piv-status` stores the reported `application` and `version` as a map in the process variable it names,
  defaulting to `pivAdapterStatus`.
- `piv-uittreksel-aanvraag` stores the response's HTTP status code in the process variable it names,
  defaulting to `uittrekselAanvraagStatus`.

## Usage

Add a service task to your BPMN process and link it to one of the actions above through a process link.

- For `piv-uittreksel-aanvraag`, configure `zaakId`, `datumAanvraag`, one or more rows in
  `aanvraaggegevens` (each with a `burgerservicenummer`, `uittrekselcode`, and optional `indicatieGratis`),
  and contact details. Any text field may be a literal value or a `pv:`/`doc:`/`case:` placeholder, for
  example `doc:/aanvrager/bsn` or `pv:zaakId`. `indicatieGratis` can be set either as a `Ja`/`Nee` selection
  or, via its input-type toggle, as a placeholder/text value resolved like the other fields.
- For `piv-status`, no fields are required; it's typically used as a connectivity check before running other
  actions.
- After either action runs, read the stored result from its `resultProcessVariable` (or the default name)
  further on in the process, e.g. `pv:uittrekselAanvraagStatus` to branch on the HTTP status code.

The example application also demonstrates calling the plugin from inside a Valtimo building block rather
than directly from a case process (`backend/app/.../case/piv-adapter/1-0-0/bpmn/piv-adapter-with-building-block.bpmn`
calling `backend/app/.../building-block/piv-adapter/1-0-0`). The building block's own document is populated
from the case document via the call activity's `inputMappings`, the plugin actions run against that building
block document, and their results are copied back onto the case document via `outputMappings` once the
building block completes.