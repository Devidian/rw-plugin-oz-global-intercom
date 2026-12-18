package de.omegazirkel.risingworld.globalintercom;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;

import de.omegazirkel.risingworld.GlobalIntercom;
import de.omegazirkel.risingworld.globalintercom.entities.ChatMessage;
import de.omegazirkel.risingworld.globalintercom.entities.GlobalIntercomPlayer;
import de.omegazirkel.risingworld.globalintercom.entities.WSMessage;
import de.omegazirkel.risingworld.tools.Colors;
import de.omegazirkel.risingworld.tools.ExternalDataConsent;
import de.omegazirkel.risingworld.tools.I18n;
import de.omegazirkel.risingworld.tools.bridge.AdvancedChatBridge;
import net.risingworld.api.Server;
import net.risingworld.api.events.player.PlayerChatEvent;
import net.risingworld.api.objects.Player;

/** Routes GI input and presents the resulting relay broadcasts. */
public final class IntercomChat {
    private static final String SEND = "gi";
    private static final String SELECT = "gi-select";
    private static final String GROUP = "global-intercom";
    private static final String ORIGIN = "📡";
    private static final String LAST_CHANNEL = "gilastch";
    private static final Pattern COLOR_TAG = Pattern.compile("</?color(?:=#?[A-Fa-f0-9]{6})?>");
    private static final Pattern COLOR_VALUE = Pattern.compile("<color=(#[A-Fa-f0-9]{3}|#[A-Fa-f0-9]{6})>");
    private static final Colors COLORS = Colors.getInstance();

    private final GlobalIntercom owner;
    private final PluginSettings settings;
    private final WebSocketHandler relay;
    private final PersonalIntercomChannel personalChannel;
    private final I18n translation;
    private volatile boolean running;

    public IntercomChat(GlobalIntercom owner, PluginSettings settings, WebSocketHandler relay,
            PersonalIntercomChannel personalChannel, I18n translation) {
        this.owner = owner;
        this.settings = settings;
        this.relay = relay;
        this.personalChannel = personalChannel;
        this.translation = translation;
    }

    public void register() {
        running = true;
        boolean send = AdvancedChatBridge.register(owner, SEND, "#", "Global Intercom", ORIGIN,
                this::sendFromAdvancedChat, GROUP);
        boolean select = AdvancedChatBridge.register(owner, SELECT, "##", "Global Intercom", ORIGIN,
                (player, text) -> select(player, text, false), GROUP);
        if (send && select) {
            AdvancedChatBridge.activateGroup(owner, GROUP);
        } else {
            AdvancedChatBridge.unregister(owner);
            GlobalIntercom.logger().warn("Could not register both Global Intercom chat routes");
        }
    }

    public void unregister() {
        running = false;
        AdvancedChatBridge.unregister(owner);
    }

    public boolean ownsStandaloneInput(Player player, String text) {
        if (AdvancedChatBridge.active(SEND)) return false;
        String raw = stripColor(text);
        return raw.startsWith("#") || legacyChannel(player) != null;
    }

    public void onChat(PlayerChatEvent event) {
        if (event.isCancelled() || AdvancedChatBridge.skipNative(SEND, event)) return;
        Player player = event.getPlayer();
        String text = stripColor(event.getChatMessage());
        if (text.startsWith("#%")) {
            player.deleteAttribute(LAST_CHANNEL);
            if (text.length() > 2) {
                event.setChatMessage("<color=#FFFFFF>" + text.substring(2));
            } else {
                if (consented(player)) notify(player, "msg.info.ch.default.reset");
                event.setCancelled(true);
            }
            return;
        }

        if (text.startsWith("#")) {
            event.setCancelled(true);
            if (text.startsWith("##")) {
                select(player, text.substring(2), true);
            } else {
                route(player, null, text.substring(1), false, true);
            }
            return;
        }

        String channel = legacyChannel(player);
        if (channel != null) {
            event.setCancelled(true);
            if (!route(player, channel, text, false, true)) player.deleteAttribute(LAST_CHANNEL);
        } else if (consented(player) && memberSnapshot(player) != null) {
            event.setChatMessage("<color=#FFFFFF>" + text);
        }
    }

    private boolean sendFromAdvancedChat(Player player, String text) {
        if ("#".equals(AdvancedChatBridge.prefix(SEND)) && text.startsWith("%")) {
            notify(player, "msg.err.ch.localprefix");
            return false;
        }
        return route(player, null, text, false, false);
    }

    private boolean select(Player player, String input, boolean standalone) {
        var selection = PersonalIntercomChannel.parseSelection(input);
        return route(player, selection.channel(), selection.text(), true, standalone);
    }

    private boolean route(Player player, String channel, String text, boolean select, boolean standalone) {
        if (!running) return false;
        if (!consented(player)) {
            player.deleteAttribute(LAST_CHANNEL);
            notify(player, "msg.err.gi.consent");
            return false;
        }
        if (!GlobalIntercom.isRelayConnected()) {
            notify(player, "msg.ws.offline");
            return false;
        }
        GlobalIntercomPlayer member = memberSnapshot(player);
        if (member == null) {
            owner.sendPlayerOnlineNotification(player);
            notify(player, "msg.err.gi.init");
            return false;
        }
        String selectedChannel;
        try {
            selectedChannel = channel == null ? personalChannel.current(player.getDbID(), settings.defaultChannel) : channel;
            if (!PersonalIntercomChannel.valid(selectedChannel)) {
                player.sendTextMessage(translation.get("msg.err.ch.length", player)
                        .replace("PH_CHANNEL", PersonalIntercomChannel.display(selectedChannel)));
                return false;
            }
            if (!member.isInChannel(selectedChannel)) {
                String channelLabel = PersonalIntercomChannel.display(selectedChannel);
                player.sendTextMessage(translation.get("msg.err.ch.nomember", player).replace("PH_CHANNEL", channelLabel)
                        + "\n" + translation.get("msg.info.ch.join", player).replace("PH_CMD_JOIN",
                                COLORS.command + "/gi join " + channelLabel + COLORS.text));
                return false;
            }
            if (select) {
                var result = personalChannel.select(player.getDbID(), settings.defaultChannel,
                        selectedChannel, member::isInChannel);
                if (result == PersonalIntercomChannel.Selection.REJECTED) return false;
                if (result == PersonalIntercomChannel.Selection.CHANGED) {
                    player.sendTextMessage(translation.get("msg.info.ch.default.changed", player)
                            .replace("PH_CHANNEL", PersonalIntercomChannel.display(selectedChannel)));
                }
            }
        } catch (RuntimeException ex) {
            GlobalIntercom.logger().warn("Could not access the Global Intercom default channel setting: " + ex.getMessage());
            notify(player, "msg.err.ch.settings");
            return false;
        }

        if (standalone && member.override) player.setAttribute(LAST_CHANNEL, selectedChannel);
        if (!text.isBlank()) send(player, selectedChannel, stripColor(text));
        return true;
    }

    private void send(Player player, String channel, String text) {
        ChatShortcutParser.Result shortcuts = ChatShortcutParser.parse(text);
        ChatMessage message = new ChatMessage(player, shortcuts.message(), channel);
        WSMessage<ChatMessage> envelope = new WSMessage<>("broadcastMessage", message);
        if (!shortcuts.hasScreenshot()) {
            relay.transmitMessageWS(player, envelope);
        } else if (!settings.allowScreenshots) {
            notify(player, "msg.screen.notallowed");
            relay.transmitMessageWS(player, envelope);
        } else {
            int screenWidth = player.getScreenResolutionX();
            float sizeFactor = screenWidth > settings.maxScreenWidth ? settings.maxScreenWidth / (float) screenWidth : 1f;
            player.createScreenshot(sizeFactor, 1, !shortcuts.screenshotWithoutGui(),
                    screenshot -> sendScreenshot(player, channel, message, envelope, screenshot));
        }
    }

    private void sendScreenshot(Player player, String channel, ChatMessage message, WSMessage<ChatMessage> envelope,
            BufferedImage screenshot) {
        if (!running) return;
        try (var bytes = new ByteArrayOutputStream()) {
            ImageIO.write(screenshot, "jpg", bytes);
            message.attachment = Base64.getEncoder().encodeToString(bytes.toByteArray());
        } catch (IOException | RuntimeException ex) {
            GlobalIntercom.logger().warn("Could not encode Global Intercom screenshot: " + ex.getMessage());
        }
        owner.dispatchServer(() -> {
            if (running && player.isConnected() && mayRead(player, channel)) relay.transmitMessageWS(player, envelope);
        });
    }

    public void present(String channel, String sender, String senderUid, String text) {
        Predicate<Player> audience = player -> mayRead(player, channel);
        if (AdvancedChatBridge.active(SEND)) {
            String base = AdvancedChatBridge.indicator(SEND);
            String origin = (base == null || base.isBlank() ? "" : base + " ")
                    + "[" + PersonalIntercomChannel.display(channel) + "]";
            if (AdvancedChatBridge.sendToChannel(SEND, sender, text, origin, hex(settings.colorOther), audience)) return;
        }

        for (Player player : Server.getAllPlayers()) {
            if (!audience.test(player)) continue;
            String color = player.getUID().equals(senderUid) ? settings.colorSelf : settings.colorOther;
            player.sendTextMessage(Colors.chatLine(color, "[" + channel.toUpperCase(Locale.ROOT) + "] "
                    + sender, text));
        }
    }

    private static String hex(String colorTag) {
        Matcher match = COLOR_VALUE.matcher(colorTag);
        return match.matches() ? match.group(1) : null;
    }

    private static GlobalIntercomPlayer memberSnapshot(Player player) {
        return GlobalIntercom.playerMap.get(player.getUID());
    }

    private static boolean consented(Player player) {
        return ExternalDataConsent.isGranted(player, ExternalDataConsent.Purpose.INTERCOM);
    }

    public String accessibleChatChannel(Player player) {
        if (!running || !GlobalIntercom.isRelayConnected() || !consented(player)) return null;
        String channel = personalChannel.current(player.getDbID(), settings.defaultChannel);
        return PersonalIntercomChannel.valid(channel) && mayRead(player, channel)
                ? PersonalIntercomChannel.display(channel) : null;
    }

    private static boolean mayRead(Player player, String channel) {
        if (!consented(player)) return false;
        GlobalIntercomPlayer member = memberSnapshot(player);
        return member != null && member.isInChannel(channel);
    }

    private static String legacyChannel(Player player) {
        GlobalIntercomPlayer member = memberSnapshot(player);
        if (member != null && !member.override) return null;
        return player.getAttribute(LAST_CHANNEL) instanceof String channel ? channel : null;
    }

    private static String stripColor(String text) {
        return COLOR_TAG.matcher(text).replaceAll("");
    }

    private void notify(Player player, String key) {
        player.sendTextMessage(translation.get(key, player));
    }
}
