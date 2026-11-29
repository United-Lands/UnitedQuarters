package org.unitedlands.quarters.object.infoscreen;

import net.kyori.adventure.audience.Audience;
import org.unitedlands.quarters.Quarters;
import org.unitedlands.quarters.api.manager.QuarterManager;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.unitedlands.classes.infoscreen.InfoScreen;

public class QuartersInfoScreen extends InfoScreen {

    private static final String PATH = "info-screens.plugin.";

    public QuartersInfoScreen(Audience audience) {
        Quarters plugin = Quarters.getInstance();

        int numQuarters = 0;
        int numCuboids = 0;
        for (Quarter quarter : QuarterManager.getInstance().getAllQuarters()) {
            numQuarters += 1;
            numCuboids += quarter.getCuboids().size();
        }

        addComponent("header", buildHeader(plugin.getName()));
        addComponent(audience, "version", PATH + "version", plugin, plugin.getPluginMeta().getVersion());
        addComponent(audience, "stats", PATH + "stats", plugin, numQuarters, numCuboids);
        addComponent(audience, "credits", PATH + "credits", plugin);
        addComponent(audience, "links", PATH + "links", plugin);
    }
}
