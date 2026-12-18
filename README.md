# Installation (prebuild)

Requires Rising World 0.9.4.5 and OZ Tools 0.38.1. The Intercom shortcut starts hidden. Your saved preference is preserved.

If a player uses an intercom chat shortcut without the external-data permission, the plugin points them to `/ozt config` instead of reporting that the intercom is still initializing.

**Build baseline:** JDK 25 (`--release 25`) and the bundled Rising World PluginAPI 0.9.4.5 JAR.

Download the latest zip files from [here (OZTools)](https://github.com/Devidian/rw-plugin-oz-tools/releases) and [here (Global Intercom)](https://github.com/Devidian/rw-plugin-oz-global-intercom/releases) and unpack them into your plugins folder.

## Filetree

Should look like this:

```css
    ── RisingWorld
        ├── Plugins
        │    ├── GlobalIntercom
        │    │    ├── i18n...
        │    │    ├── HISTORY.de.md
        │    │    ├── HISTORY.md
        │    │    ├── OZGlobalIntercom.jar
        │    │    ├── README.de.md
        │    │    ├── README.md
        │    │    └── settings.<world>.json
        │    ├── Tools
        │    │    ├── assets...
        │    │    │── lib
        │    │    │    ├── gson-2.8.5.jar
        │    │    │    ├── javax.websocket-api-1.1.jar
        │    │    │    ├── tyrus-standalone-client-1.15.jar
        │    │    │    :
        │    │    ├── HISTORY.md
        │    │    ├── README.md
        │    │    └── OZTools.jar
        :    :
```

## Contributor Workflow

- Review `AGENTS.md`, `PLANS.md`, `.codex/agents.toml`, and `.codex/skills/` before making structural changes.
- Verify Rising World API usage with `scripts/verify-plugin-api.sh` when adding or changing API calls.
- Run `mvn -B -DskipTests package` and `mvn -B test` before release-facing changes are merged.
- Use `RUNTIME_TESTING.md` and `scripts/docker-runtime-smoke.sh <PluginFolderName>` for runtime smoke tests when behavior changes need server validation.
- Keep `README.md` and `HISTORY.md` current and use Conventional Commit titles for commits and PRs.

## Admin Settings And Status

Global Intercom registers safe admin `PluginSettings` metadata through OZTools.
The default relay endpoint is `wss://rw-gi.omega-zirkel.de/ws`.

Admins can edit grouped logging, runtime, relay, chat color, player-message, and
screenshot settings from the shared Tools settings UI. Integer filtering for
`maxScreenWidth` is provided by OZTools.

The `/gi info` and `/gi status` commands open the shared OZTools plugin
Info/Status panel. The plugin radial menu entry opens the same panel using the
portfolio-wide Info/Status icon. The panel reports relay connection state,
player channel state, language data, and selected runtime settings.

## Personal GI default channel

By default, `#message` sends to the configured server default channel. Use
`##channel` to choose a personal default or `##channel message` to choose it
and send a message. The channel must be accessible to you. You only receive a
confirmation when the effective default changes.

Find your current choice under **Saved Data** in the Plugin Manager. It is
stored per player on the local game server and survives reconnects and restarts.
It is separate from the relay's `/gi save` option and the standalone chat
override. `#%` clears that session override. If you lose membership in your
selected GI channel, join it again or select another with `##`.

The Advanced Chat tooltip shows the personal channel only while the relay is connected and the player has consented and can read that channel.

With compatible Advanced Chat priority enabled, Advanced Chat owns the
registered GI routes and presents relay messages with their channel indicator.
The AC configuration can change the routing prefixes, which default to `#`
and `##`. GI validates consent and channel membership in both routing modes.

## Relay Contract

The current WebSocket relay contract is documented in
[docs/relay-contract.md](docs/relay-contract.md). Modernization keeps existing
event names, payload shapes, and relay behavior unchanged so the Java plugin can
remain compatible while `rw-girs` relay work is prepared.

## JSON-only distribution

Settings defaults (`settings.default.json`) and translations (`i18n/*.json`)
are shipped only as JSON. Legacy default and translation `.properties` files
are no longer included. Runtime settings remain world-scoped as
`settings.<world>.json`; migration of an existing `settings.properties` and
its backup remains supported. Updating the package does not delete old files
already present on the server. Use `mvn clean package` for a fresh local
package; ZIP assembly also excludes stale legacy settings and translations.

## Maintenance

Incoming relay frames are decoded once before dispatch.
