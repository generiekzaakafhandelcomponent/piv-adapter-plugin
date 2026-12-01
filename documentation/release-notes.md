# Release notes

Overzicht van wijzigingen per versie van de PIV Adapter plugin.

## 0.0.8

Ondersteuning voor Valtimo 13.48.0.

## 0.0.1

Eerste opzet

## 0.0.5

Added support for PIV

## 0.0.6

Adding release notes

## 0.0.7

- Renamed the plugin artifact from `piv-adapter-plugin` to `piv-adapter`.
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
