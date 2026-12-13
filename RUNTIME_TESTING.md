# Runtime Testing

Standard runtime smoke-test flow for `rw-plugin-oz-*` repositories.

## Prerequisites

- Docker image: `devidian/rising-world-docker:latest`
- Server root inside the container: `/appdata/rising-world/dedicated-server`
- Plugin deployment directory: `/appdata/rising-world/dedicated-server/Plugins`
- Log directory: `/appdata/rising-world/dedicated-server/Logs`

## Local workflow

1. Build the plugin:
   - `mvn -B -DskipTests package`
2. Copy the built plugin folder from `dist/<PluginName>/` into the server plugin directory.
3. Start or restart the Rising World server.
4. Inspect the latest files in `/appdata/rising-world/dedicated-server/Logs`.

## Minimum smoke-test expectations

- The plugin loads without startup exceptions.
- The plugin folder contents are complete after deployment.
- Plugin commands or the main advertised feature can be exercised once.
- No new severe warnings or stack traces appear in startup logs.

## Helper script

Use the repository helper when the server filesystem is locally reachable:

```bash
scripts/docker-runtime-smoke.sh <PluginFolderName>
```

The script deploys `dist/<PluginFolderName>/` into the configured plugin path and prints the newest log files for inspection.


## Personal GI channel and Advanced Chat

Use two consented players who share two GI channels and one recipient who lacks
membership or has declined GI consent.

1. With Advanced Chat priority off, send `#first` and confirm only members of
   the server default receive it. Use `##other` and confirm one change
   notification with no chat delivery.
2. Repeat `##other` and check for no notification. Send `#second` and confirm
   exactly one copy in the personal default channel. Check Saved Data, then
   reconnect and restart. The stored channel should remain the same.
3. Try `##private should-not-send` without access, then leave `other` and send
   `#must-not-be-local`. Each should report the membership issue and deliver
   no chat to any destination.
4. Enable Advanced Chat priority and repeat the above with the configured GI
   prefixes. Verify the origin includes the relay channel, is hidden when AC
   indicators are disabled, and the sender sees one relay echo.
5. Send ordinary local chat during AC priority and confirm GI sees no relay
   message. Reload AC and GI separately and repeat one local and one GI send.
   Verify GI standalone operation with AC disabled.
