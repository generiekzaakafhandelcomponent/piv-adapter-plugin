# Release notes

Overzicht van wijzigingen per versie van de PIV Adapter plugin.

## 2.0.0

Vereist Valtimo 13.57.0 of hoger. De plugin is bijgewerkt naar Spring Boot 4 en Jackson 3 en werkt daardoor niet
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
