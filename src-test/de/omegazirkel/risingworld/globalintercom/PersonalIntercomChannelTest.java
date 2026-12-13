package de.omegazirkel.risingworld.globalintercom;

import static de.omegazirkel.risingworld.globalintercom.PersonalIntercomChannel.Selection.CHANGED;
import static de.omegazirkel.risingworld.globalintercom.PersonalIntercomChannel.Selection.REJECTED;
import static de.omegazirkel.risingworld.globalintercom.PersonalIntercomChannel.Selection.UNCHANGED;
import static org.junit.Assert.assertEquals;

import java.sql.DriverManager;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import de.omegazirkel.risingworld.tools.PlayerSettings;

public class PersonalIntercomChannelTest {
    @Rule public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void savedDefaultPersistsAndDoesNotAffectOtherPlayers() throws Exception {
        String database = "jdbc:sqlite:" + folder.newFile("intercom.db").getPath();
        try (var connection = DriverManager.getConnection(database)) {
            var channels = new PersonalIntercomChannel(new PlayerSettings(connection));
            assertEquals("global", channels.current(42, " Global "));
            assertEquals(CHANGED, channels.select(42, "global", "friends", "friends"::equals));
            assertEquals(UNCHANGED, channels.select(42, "global", "friends", "friends"::equals));
            assertEquals("global", channels.current(43, "global"));
        }
        try (var connection = DriverManager.getConnection(database)) {
            var channels = new PersonalIntercomChannel(new PlayerSettings(connection));
            assertEquals("friends", channels.current(42, "global-new"));
            assertEquals("global-new", channels.current(43, "global-new"));
        }
    }

    @Test
    public void invalidAndInaccessibleChannelsLeaveSelectionUnchanged() throws Exception {
        try (var connection = DriverManager.getConnection("jdbc:sqlite::memory:")) {
            var channels = new PersonalIntercomChannel(new PlayerSettings(connection));
            assertEquals(CHANGED, channels.select(42, "global", "friends", channel -> true));
            assertEquals(REJECTED, channels.select(42, "global", "ab", channel -> true));
            assertEquals(REJECTED, channels.select(42, "global", "x".repeat(21), channel -> true));
            assertEquals(REJECTED, channels.select(42, "global", "two words", channel -> true));
            assertEquals(REJECTED, channels.select(42, "global", "private", channel -> false));
            assertEquals("friends", channels.current(42, "global"));
        }
    }

    @Test
    public void explicitlySelectingServerDefaultSavesItWithoutAChangeNotification() throws Exception {
        try (var connection = DriverManager.getConnection("jdbc:sqlite::memory:")) {
            var channels = new PersonalIntercomChannel(new PlayerSettings(connection));
            assertEquals(UNCHANGED, channels.select(42, "global", "global", channel -> true));
            assertEquals("global", channels.current(42, "global-new"));
        }
    }

    @Test
    public void parsesSelectionWithAndWithoutMessage() {
        assertEquals(new PersonalIntercomChannel.SelectionInput("friends", ""),
                PersonalIntercomChannel.parseSelection("Friends  "));
        assertEquals(new PersonalIntercomChannel.SelectionInput("friends", "Hello there"),
                PersonalIntercomChannel.parseSelection("  FRIENDS\tHello there"));
        assertEquals(new PersonalIntercomChannel.SelectionInput("", ""),
                PersonalIntercomChannel.parseSelection(""));
    }
}
