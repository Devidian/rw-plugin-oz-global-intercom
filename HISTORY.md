# Changelog

## Unreleased

## [0.19.3] - 2026-12-18

- The Advanced Chat tooltip now shows your personal Intercom channel when connected and authorized. The channel name stays hidden when access is unavailable.
- Requires Rising World 0.9.4.5 and OZ Tools 0.38.1.

## [0.19.2] - 2026-12-18

- The Intercom shortcut starts hidden. Your saved preference is preserved.
- Requires Rising World 0.9.4.5 and OZ Tools 0.37.0.

## [0.19.1] - 2026-12-14

- Connect directly to `wss://rw-gi.omega-zirkel.de/ws` by default so an outage of the legacy proxy no longer interrupts new connections using the default settings.
- Existing world settings are preserved. To switch an existing world, update webSocketURI in its settings file.
- Requires OZ Tools 0.36.0 or later.

## [0.19.0] - 2026-12-13

- Select a personal default channel with ##channel and send via #message. Inspect the selection in Saved Data.
- Support optional Advanced Chat routing and show the actual channel beside the origin indicator.
- Requires OZ Tools 0.36.0. Install Tools first. Chat colors apply through the colon and message text stays white.

## [0.18.3] - 2026-12-01 | Rising World 0.9.4

- Update the provided Rising World Plugin API to 0.9.4.


## [0.18.2] - 2026-11-27 | OZ Global Intercom message delivery

- Incoming messages are decoded once, with the existing relay format and consent behavior preserved.

## [0.17.0] - 2026-09-23 | JSON-only settings runtime

- change: use JSON-only world settings and require manual transfer of legacy Properties values.

## [0.16.2] - 2026-09-05 | Translation fixes

- fix: resolve chat, welcome, channel and status messages using the JSON translation keys.
- fix: map legacy relay response codes to JSON translation keys without changing the relay protocol.
- fix: add missing reconnect and initialization messages in all four languages and correct Russian on/off keys.
- test: cover message translation keys and locale-independent relay code mapping.

## [0.16.1] - 2026-09-05 | PluginAPI compatibility

- build: update the bundled PluginAPI and JSON settings baseline for the native web release wave.
- change: migrate Global Intercom settings and translations to JSON while retaining existing relay configuration.

## [0.16.0] - 2026-08-11 | Relay server presence

- feat: register the configured server short name with compatible GIRS relays
  for channel-presence lists

## [0.15.11] - 2026-08-05 | CI maintenance

- build: maintain the GitHub Actions release workflow.

## [0.15.10] - 2026-07-24 | Runtime architecture

- refactor: keep the plugin entry point limited to lifecycle wiring and event delegation
- change: update the shared OZ Tools dependency to version 0.23.8

## [0.15.8] - 2026-07-21 | Shared Tools update

- change: update the shared OZ Tools dependency to version 0.23.1

## [0.15.7] - 2026-07-20 | Advanced button controls

- change: update the shared OZ Tools UI dependency to the stable button controls

## [0.15.6] - 2026-07-20 | Player settings clarity

- fix: show only the available Global Intercom shortcut setting instead of an
  incorrect empty-settings notice
- change: publish canonical GitHub release metadata for the OZ Tools update
  catalogue

## [0.15.5] - 2026-07-17 | Thread-runtime validation closure

- docs: archive the completed WebSocket threading plan

## [0.15.4] - 2026-07-14 | Icon set polish

- change: rename the Global Intercom icon key to its final semantic name

## [0.15.3] - 2026-06-26 | Relay reconnect recovery

- fix: resync online players after WebSocket reconnect so relay state is restored after GIRS restarts
- fix: rejoin transient player channels after reconnect when relay persistence has no saved channel list
- fix: continue incoming broadcasts when one online player has not finished GI initialization

## [0.15.2] - 2026-06-25 | Screenshot relay compatibility

- fix: parse `+screen`, `+s`, `+screennogui`, and `+sng` as screenshot shortcuts and replace them with the screenshot icon in relayed chat
- fix: preserve relay broadcast source metadata and attachment data when parsing incoming WebSocket messages

## [0.15.1] - 2026-06-13 | Callback thread safety

- fix: dispatch WebSocket-driven game operations onto the server thread
- fix: parse WebSocket payloads before dispatching game operations
- refactor: dispatch immutable relay message values instead of mutable parsed entities
- test: cover broadcast and player-event relay parsing
- fix: separate transport-only WebSocket sends from player-aware response handling
- fix: avoid retaining `Player` objects in asynchronous screenshot callbacks

## [0.15.0] - 2026-06-08 | Persisted player settings

- feat: add Global Intercom player shortcut visibility setting for `/ozt` and inventory shortcuts
- change: persist Global Intercom player runtime settings through shared `PlayerSettings`
- change: use one-time plugin i18n loading during enable

## [0.14.0] - 2026-05-26 | Shared plugin menu and status panel

- fix: keep the Global Intercom PlayerSettings card within the shared Tools settings width
- change: use the dedicated Global Intercom icon in the shared Tools plugin menu
- feat: add a default Global Intercom PlayerSettings page
- feat: add Global Intercom radial Info/Status entry using the shared Tools info icon
- feat: add shared Tools Info/Status provider for Global Intercom and route `/gi info` plus `/gi status` to it
- feat: expose grouped admin PluginSettings metadata for all safe Global Intercom settings
- docs: document the current WebSocket relay contract for `rw-girs` compatibility work
- fix: restore colored one-line plugin welcome message
- build: align bundled PluginAPI jar and Maven dependency version
- docs: standardize agent prompts, PR checklist, and runtime smoke-test guidance
- build: add API verification helper and stricter CI/release validation flow
- build: package only `README.md` and `HISTORY.md` into release artifacts

## [0.13.0] - 2025-12-08 | CI Workflow, settings refactoring

- refactor,BREAKING: updated OZTools to `0.10.0`, which includes breaking changes (I18n)
- ci: enabled pr workflow, fix permission for release [0.12.5]
- ci: fix jar copy phase [0.12.6]
- ci: fix package zipping include Plugin Directory [0.12.6]
- ci: fix package access (downloading tools from gh-maven) [0.12.8]
- build: fix empty jar issue [0.12.7]
- docs: fix README.md [0.12.6]

## [0.12.4] - 2025-11-26 | Unity refactoring

- refactor: updated for unity
- ci: added github workflow
- chore: moved to new repository

## [0.11.0] - 2019-12-10

- moved WSClientEndpoint to tools 0.7.0
- moved dependency jars for websockets to tools 0.7.0
- nullPointerException in SP when GI Player is not loaded.

## [0.10.2] - 2019-05-02

- Minimal installation information added to README.md
- regex for color string did not know numbers (now it does!)

## [0.10.1] - 2019-05-02

- Exception thrown when typeing `/gi` without parameter

- default language of \*.md files is now English

## [0.10.0] - 2019-03-18

- property `restartOnUpdate` in `settings.properties` should now work.

- Command `help|info` was split, `help` now shows commands, `info` shows plugin description (coming soon)

## [0.9.0] - 2019-03-15

- now using tools.jar in version 0.4.1
- text colors were removed from `GlobalIntercom` class, now Colors from tools will be used
- motd removed, its now called `plugin welcome message` and can only be turned on/off in the settings. The text definition has moved to the language files so every user can read the plugin welcome in his language (so far translated)
- Plugin enabled message now triggert in onEnabled
- initSettings now sends settings loaded message to serverlog
- if you write `+screen` into a message, a screenshot will be uploaded that can be viewed in discord (not ingame on other servers!)
- in the `settings.properties` you can set screenshots on/off and the maximum screen resolution (width of the image)

## [0.8.2] - 2019-01-29

- now using tools.jar in version 0.3.0
- translation (ru) by Galochka updated (some non-latin-letters)
- missing `break;` in `/gi save` command
- `/gi join` and `/gi leave` could not be called without channel name
- no more listener to `registerPlayer` & `unregisterPlayer` events

## [0.8.2] - 2019-01-27

- the plugin-shared lib `tools.jar` must now be placed into `/plugins/shared/lib/tools.jar`
- ru.properties now translated by `Galochka`

## [0.8.1] - 2019-01-25

- translation file for french (fr) translated by google from en
- translation file for russian (ru) translated by (initialized by google translation from en)
- `/gi status` shows your current locale (en,de,...) and system locale
- `/gi status` shows the used locale (en,de,...)
- motd is now false by default
- now `player.getSystemLanguage()` is used instead of `player.getLanguage()`
- updated version of tools.jar (0.2.0) IMPORTANT: if you use my DiscordPlugin too, be sure both have 0.2.0! remove all lower versions!

## [0.8.0] - 2019-01-24

- Multiple PlayerMessage classes to handle extended communication with RelayServer
- i18n files for translation (de/en)
- translated almost every texts
- you can create your own channels with passwords if you like (must save your settings on the server therefore)
- now using `de.omegazirkel.risingworld.tools` package for logging
- new Command `/gi save true|false`
- new Command `/gi create channelname [password]`
- new Command `/gi close channelname`
- replaced all player.attributes except current default channel with GiPlayer object that holds these settings
- you can now only join channels that were created before
- `/gi status` and `/gi help` were adjusted
- `/gi status` shows now a list of channels you are currently in
- server settings `overrideDefault` was removed, only player settings count and will be false by default

## [0.7.2] - 2019-01-15

- public method to check if an ChatEvent is a GI Chat Message

## [0.7.1] - 2019-01-15

- null pointer exception caused in onDisable()

## [0.7.0] - 2019-01-08

- new settings `joinDefault=false`. If you set this to `true`, players will join default channel on connect (~ like before < 0.7.0). This allows servers to deactivate default channels for players that don't like to chat and might get annoyed when they have to leave the channel everytime.
- if you try posting into a GI channel that you have not joined yet, you will get a notice but your text does not proceed to local chat anymore.
- if you just want to change your chatOverride channel back to local you can now do this with just typing `#%`. There will be no empty message now.

## [0.6.1] - 2019-01-05

- `/gi info` slightly changed output
- project is now a maven project
- `/gi status` shows now plugin version

## [0.6.0]

- changed: replaced MongoDB libs with WebSocket, no direct database access from now on.

## [0.5.0]

- fixed: in local chat the first to letters were cut off accidently
- changed: chat-override is now off (false) by default, turn it on in your `settings.properties` if you like
- new command: you can force chat-override to be on or off by yourself as player. Just type `/gi override [true|false]` to override server settings (this is currently stored per session, you have to set it on every new login to mp or sp game)

## [0.4.1]

- Change/Fix: whitespaces before and after chat message will now be removed

## [0.4.0]

- new feature: gi remembers your last channel, just press enter and write! Type `#%text` to return to yourl local server chat. (this is stored per session and returns to default for each login)
- new feature: Chat colors can be adjusted in `settings.properties`
- new command: `/gi status` shows your current chat channel and the database connection status.
- changed: Only channel and player name are colored, text is white (default)

## [0.3.1]

- fixed: reinstalled database to fix access, changed default port to 47017

## [0.3.0]

- new command: `/gi info` shows usage
- new: you can now configure motd in the `settings.properties` file
- new: you can now change the default channel for your server in the `settings.properties` file (default: `global`)

## [0.2.0]

- new feature/command: Custom-Chat-Channels `/gi join|leave channelName` (Currently stored per session yo have to re-enter on each login)
- new feature/command: global chat can be turned off by user with `/gi leave global`

## [0.1.0]

- initial plugin, basic features
