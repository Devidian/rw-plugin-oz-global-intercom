package de.omegazirkel.risingworld.globalintercom.ui;

import de.omegazirkel.risingworld.GlobalIntercom;
import de.omegazirkel.risingworld.tools.I18n;
import de.omegazirkel.risingworld.tools.ui.BasePlayerPluginSettingsPanel;
import de.omegazirkel.risingworld.tools.ui.OZUIElement;
import de.omegazirkel.risingworld.tools.ui.InventoryOverlayPanel;
import de.omegazirkel.risingworld.tools.ui.PlayerPluginSettings;
import de.omegazirkel.risingworld.tools.ui.PluginShortcutVisibility;
import net.risingworld.api.objects.Player;
import net.risingworld.api.ui.style.Unit;

public class GlobalIntercomPlayerPluginSettings extends PlayerPluginSettings {
    public GlobalIntercomPlayerPluginSettings(String pluginVersion) {
        this.pluginLabel = GlobalIntercom.name;
        this.pluginVersion = pluginVersion;
    }

    private I18n t() {
        return I18n.getInstance(GlobalIntercom.name);
    }

    @Override
    public BasePlayerPluginSettingsPanel createPlayerPluginSettingsUIElement(Player uiPlayer) {
        return new BasePlayerPluginSettingsPanel(uiPlayer, pluginLabel) {
            @Override
            protected void redrawContent() {
                flexWrapper.removeAllChilds();
                flexWrapper.addChild(shortcutSetting(uiPlayer));
            }

            protected OZUIElement shortcutSetting(Player uiPlayer) {
                OZUIElement element = defaultSettingsContainer();
                element.addChild(defaultSettingsLabel(t().get("tc.label.global.intercom.shortcut", uiPlayer)));
                boolean visible = shortcutVisible(uiPlayer);
                element.addChild(switchButtons(uiPlayer, visible, event -> {
                    if (GlobalIntercom.playerSettings != null) {
                        GlobalIntercom.playerSettings.setBoolean(uiPlayer.getDbID(), shortcutKey(), !visible);
                        InventoryOverlayPanel.refreshAllVisible();
                    }
                    redrawContent();
                }));
                return element;
            }
        };
    }

    public static boolean shortcutVisible(Player player) {
        return player != null && GlobalIntercom.playerSettings != null
                && GlobalIntercom.playerSettings.getBoolean(player.getDbID(), shortcutKey()).orElse(false);
    }

    private static String shortcutKey() {
        return PluginShortcutVisibility.playerSettingKey(GlobalIntercom.name);
    }
}
