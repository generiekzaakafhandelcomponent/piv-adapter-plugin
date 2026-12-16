# Release notes

Overzicht van wijzigingen per versie van de PIV Adapter plugin.

## 2.0.0

Vereist Valtimo 13.58.0 of hoger. De plugin is bijgewerkt naar Spring Boot 4 en Jackson 3 en werkt daardoor niet
meer met eerdere Valtimo-versies.

## 0.0.1

Eerste opzet

## 0.0.5

Added support for PIV

## 0.0.6

Adding release notes

## 0.0.7

Renamed the plugin artifact from `piv-adapter-plugin` to `piv-adapter`.

## 0.0.8

Ondersteuning voor Valtimo 13.48.0.

## 1.0.1

- Renamed the `EsbClient` class (and its Spring bean) to `PivAdapterEsbClient` to avoid a bean name/type
  collision when this plugin is loaded alongside other ESB-based plugins in the same application context.

## 1.0.0

First stable release.

- Upgraded Valtimo dependencies to 13.56.0 and updated the PIV Adapter API paths accordingly.
- Added mTLS client-certificate support (`mTlsSslContextConfiguration`) and an `authenticationEnabled`
  toggle for the outgoing REST client.
- Added OAuth2 client-credentials authentication (Entra ID) for the Rotterdam API, via new `tokenBaseUrl`,
  `tenantUuid`, `tokenClientId`, `tokenSecret`, and `hipName` plugin properties.
- Added placeholder (`pv:`/`doc:`/`case:`) resolution to all `piv-uittreksel-aanvraag` fields, including
  each row in `aanvraaggegevens`.
- Added a `resultProcessVariable` property to `piv-uittreksel-aanvraag`, storing the response's HTTP status
  code (defaults to `uittrekselAanvraagStatus`), matching the existing `piv-status` action.
- Wired the `piv-status` action up to a real PIV Adapter status call.
- Removed the `piv-binnen-verhuis-aanvraag` and `piv-buiten-verhuis-aanvraag` actions; the plugin now covers
  only uittreksels.
- Added an example of calling the plugin from inside a building block, including propagating case data in
  and status results back out, to the example application.

## 1.1.0

- Added `indicatieGratis` support to each `aanvraaggegevens` row of `piv-uittreksel-aanvraag`, including
  placeholder (`pv:`/`doc:`/`case:`) resolution.

## 1.1.1

- Renamed the example case configuration (document definition, forms, process links, BPMN) to use the
  `piv-adapter` naming consistently.

## 1.1.2

- Fixed publishing: the `cn.lalaki.central` Gradle plugin was delisted from the Gradle Plugin Portal's
  index, breaking `./gradlew :backend:plugin:publishToCentralPortal`. `pluginManagement` now also falls
  back to Maven Central, where the plugin is still resolvable.

## 1.1.3

- Added a WireMock stub for the OAuth2 client-credentials token endpoint (`fetchAccessToken`), so the
  example application can run end-to-end locally without a real Entra ID tenant.
- Renamed the example app's `pivadapter` WireMock path and env var names (e.g. `TOKEN_BASE_URL` →
  `HIP_TOKEN_BASE_URL`, `TENANT_UUID` → `HIP_TENANT_UUID`, `TOKEN_CLIENT_ID` → `PIV_TOKEN_CLIENT_ID`,
  `TOKEN_SECRET` → `PIV_TOKEN_SECRET`, `HIP_NAME` → `PIV_HIP_NAME`) to `piv-adapter` consistently and to
  disambiguate which service each configuration value belongs to.
- **Breaking:** renamed the `baseUrl` plugin property to `pivAdapterBaseUrl`, to disambiguate it from
  `tokenBaseUrl`. Existing plugin configurations must be updated to use the new property name.

## 1.2.0

- `mTlsSslContextConfiguration` is no longer a required plugin property; it is only needed when
  `authenticationEnabled` is `"true"`.
