# Getting Started

This repository is a template GZAC (Generieke Zaakafhandelcomponent) Valtimo plugin. It ships a working
reference implementation — the **PIV Adapter plugin** — so you can see a complete backend/frontend plugin
pair before building your own. Use this guide to turn your copy of the template into your own plugin.

## Prerequisites

- Java 21
- Node 22.x (see `.nvmrc`; run `nvm use 22`)
- [Docker (Desktop)](https://www.docker.com/products/docker-desktop/) — required for the backend's test suite
  and the example app's dependencies (Postgres, Keycloak, a ZGW stack, a PIV WireMock stub, etc.)

## 1. Copy the repository

Fork or copy this repository into your own project. The two halves — `backend/` and `frontend/` — are built,
versioned, and released independently, so you can rename and iterate on them separately.

## 2. Rename the backend plugin

The backend plugin lives in `backend/plugin`. To turn it into your own plugin:

1. **Artifact identity** — update `backend/plugin/plugin.properties`:
   ```properties
   pluginGroupId=com.ritense.valtimoplugins
   pluginArtifactId=<your-plugin-artifact-id>
   pluginVersion=0.0.1
   ```
2. **Package names** — rename the `com.ritense.valtimoplugins.pivadapter.*` packages (under
   `backend/plugin/src/main/kotlin` and `backend/plugin/src/test/kotlin`) to your own package.
3. **Plugin key** — in your renamed `PivAdapterPlugin.kt`, change the `@Plugin(key = "piv-adapter", ...)`
   annotation's `key` to a key unique to your plugin. This key is the one source of truth for routing
   actions, and it **must** match the `pluginId` you configure on the frontend side (step 3).
4. **OpenAPI client** — if your plugin calls its own REST API, replace
   `backend/plugin/src/main/resources/piv-adapter-openapi.yaml` with your own spec, and update the
   `openApiGenerate { ... }` block (generator package name, etc.) in `backend/plugin/build.gradle.kts`
   accordingly. The REST client under `client.models`/`client.apis` is generated from this spec — don't
   hand-edit the generated sources, edit the spec instead.
5. **Docker Compose project name** — update `setProjectName(...)` in the `dockerCompose { ... }` blocks of
   `backend/plugin/build.gradle.kts` and `backend/app/build.gradle.kts` so containers, networks, and volumes
   are named after your plugin rather than `piv-adapter`.

## 3. Rename the frontend plugin library

The frontend plugin library lives in `frontend/projects/plugin`. To rename it:

1. **npm package name** — update `name` in `frontend/projects/plugin/package.json` (this is the published
   package name, e.g. `@valtimo-plugins/<your-plugin-name>`, and may differ from the Gradle artifact name).
2. **Plugin specification** — in `piv-adapter-plugin.specification.ts`, set `pluginId` to the **same key**
   you chose for the backend's `@Plugin` annotation, and update `functionConfigurationComponents` to map
   each of your `@PluginAction` keys to its configuration component.
3. **Angular module and components** — rename `PivAdapterPluginModule` and the components under
   `components/`, keeping each backend action's configuration component registered in both
   `functionConfigurationComponents` and the Angular module's `declarations`/`exports`.
4. **Translations** — `pluginTranslations` in the specification file holds all UI strings per locale
   (`nl`/`en`) inline; there is no separate i18n file to update.

## 4. Update the configurator metadata

`valtimo-configurator-metadata.json` at the repo root is consumed by the Valtimo plugin configurator and
must stay in sync whenever you rename the plugin:

- `backend[].import` must equal `com.ritense.valtimoplugins:<pluginArtifactId>` from
  `backend/plugin/plugin.properties`.
- `frontend.import` must equal the `name` in `frontend/projects/plugin/package.json`.
- `frontend.codeAdditions[].spec`/`.module` must match the exported specification constant and Angular
  module class names you chose in step 3.

The `plugin-pr-reviewer` subagent (`.claude/agents/plugin-pr-reviewer.md`) checks this cross-referencing in
detail and is useful for reviewing a PR that touches plugin actions.

## 5. Add your plugin logic

With the renaming done, build out your plugin the same way the PIV Adapter reference implementation does:

- One method per `@PluginAction` in your plugin class, with `@PluginActionProperty`-annotated parameters for
  each configurable field (nullable for optional fields).
- One `@PluginProperty` field per plugin-instance-level configuration value (e.g. a base URL, credentials).
- One Angular configuration component per action/plugin, implementing `FunctionConfigurationComponent` /
  `PluginConfigurationComponent`, registered in the specification file.

See [Plugin Documentation](plugin.md) for a worked example of this action ↔ configuration-component mapping
using the included PIV Adapter plugin, and the
[Custom Plugin Definition](https://docs.valtimo.nl/features/plugins/plugins/custom-plugin-definition) Valtimo
docs for the framework-level concepts.

## 6. Verify your plugin

```shell
# Backend: compiles, regenerates the OpenAPI client, and runs the plugin's tests (requires Docker running)
./gradlew :backend:plugin:test

# Frontend: lints and builds the publishable plugin library
cd frontend
npm install
npm run lint
npm run build --workspace=projects/plugin
```

To see your plugin running end-to-end in a real Valtimo application, see the
[Example Application](example-application.md) guide — the example app in `backend/app`/`frontend` already
wires in the PIV Adapter plugin, so it's a good starting point to swap in your own.

## Releasing

Backend and frontend are published independently, each only when its own files change on a push to
`main`/`v12` (`publish-backend.yaml` and `publish-frontend.yaml`). The backend version comes from
`plugin.properties` and dual-publishes to Sonatype/Maven Central and S3; the frontend version comes from
`package.json`. See [Release notes](release-notes.md) for the version history of the included PIV Adapter
plugin.