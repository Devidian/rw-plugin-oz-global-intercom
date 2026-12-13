package de.omegazirkel.risingworld.globalintercom;

import java.util.Locale;
import java.util.function.Predicate;

import de.omegazirkel.risingworld.tools.PlayerSettings;

/** Server-local GI channel preference. Relay membership is verified separately on every use. */
public final class PersonalIntercomChannel {
    private static final String KEY = "oz.globalintercom.defaultChannel";
    private final PlayerSettings settings;

    public PersonalIntercomChannel(PlayerSettings settings) {
        this.settings = settings;
    }

    public String current(int playerId, String serverDefault) {
        return settings.getString(playerId, KEY).orElseGet(() -> normalize(serverDefault));
    }

    public Selection select(int playerId, String serverDefault, String channel, Predicate<String> membership) {
        if (!valid(channel) || !membership.test(channel)) return Selection.REJECTED;
        boolean changed = !channel.equals(current(playerId, serverDefault));
        settings.setString(playerId, KEY, channel);
        return changed ? Selection.CHANGED : Selection.UNCHANGED;
    }

    static boolean valid(String channel) {
        return channel.length() >= 3 && channel.length() <= 20
                && channel.codePoints().noneMatch(character ->
                        Character.isWhitespace(character) || Character.isISOControl(character));
    }

    static String normalize(String channel) {
        return channel.strip().toLowerCase(Locale.ROOT);
    }

    public static String display(String channel) {
        return channel.replace('<', '‹').replace('>', '›');
    }

    static SelectionInput parseSelection(String text) {
        String[] parts = text.strip().split("\\s+", 2);
        return new SelectionInput(normalize(parts[0]), parts.length == 2 ? parts[1] : "");
    }

    public enum Selection { REJECTED, CHANGED, UNCHANGED }

    record SelectionInput(String channel, String text) {}
}
