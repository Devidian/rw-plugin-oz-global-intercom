package de.omegazirkel.risingworld.globalintercom.ui;

import java.util.function.Function;

import de.omegazirkel.risingworld.globalintercom.PersonalIntercomChannel;
import de.omegazirkel.risingworld.tools.I18n;
import de.omegazirkel.risingworld.tools.ui.BasePlayerPluginDataPanel;
import de.omegazirkel.risingworld.tools.ui.PlayerPluginData;
import net.risingworld.api.objects.Player;

public final class GlobalIntercomPlayerPluginData extends PlayerPluginData {

    private final Function<Player, String> personalChannel;

    public GlobalIntercomPlayerPluginData(String pluginName, String pluginVersion, Function<Player, String> personalChannel) {
        this.pluginLabel = pluginName;
        this.pluginVersion = pluginVersion;
        this.personalChannel = personalChannel;
    }

    @Override
    public BasePlayerPluginDataPanel createPlayerPluginDataUIElement(Player player) {
        return new BasePlayerPluginDataPanel(player, pluginLabel) {
            @Override
            protected void redrawContent() {
                flexWrapper.removeAllChilds();
                var label = defaultEmptyStateLabel();
                label.setText(I18n.getInstance(pluginLabel).get("tc.data.default.channel", player)
                        .replace("PH_CHANNEL", PersonalIntercomChannel.display(personalChannel.apply(player))));
                flexWrapper.addChild(label);
            }
        };
    }
}
