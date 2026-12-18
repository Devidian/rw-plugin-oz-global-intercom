# Player channel operations, commands and settings
<!-- codemap-id: rw-plugin-oz-global-intercom/channels -->

## Responsibility

Player channel operations, commands and settings. The plugin owns player channel behavior. The personal default lives in the existing local
player-settings database. Relay membership remains authoritative. GI can register
its two routing prefixes as a group with the OZ Tools Advanced Chat bridge.
The optional `accessibleChatChannel` lookup returns the display name only after connection, consent and read-access checks.
Relay message payloads are under entities.

## Source and tests

- [`GlobalIntercomRuntime`](../../src/de/omegazirkel/risingworld/GlobalIntercomRuntime.java)
- [`IntercomChat`](../../src/de/omegazirkel/risingworld/globalintercom/IntercomChat.java)
- [`PersonalIntercomChannel`](../../src/de/omegazirkel/risingworld/globalintercom/PersonalIntercomChannel.java)
- [`PersonalIntercomChannelTest`](../../src-test/de/omegazirkel/risingworld/globalintercom/PersonalIntercomChannelTest.java)
- [`GlobalIntercomPlayer`](../../src/de/omegazirkel/risingworld/globalintercom/entities/GlobalIntercomPlayer.java)
- [`ChatShortcutParser`](../../src/de/omegazirkel/risingworld/globalintercom/ChatShortcutParser.java)
- [`PluginSettings`](../../src/de/omegazirkel/risingworld/globalintercom/PluginSettings.java)
- [`ChatShortcutParserTest`](../../src-test/de/omegazirkel/risingworld/globalintercom/ChatShortcutParserTest.java)

See the [repository index](../README.md) for lifecycle, build and cross-repository dependencies.
