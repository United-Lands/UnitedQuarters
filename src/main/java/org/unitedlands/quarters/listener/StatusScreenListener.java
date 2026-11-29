package org.unitedlands.quarters.listener;

// import net.kyori.adventure.text.Component;
// import net.kyori.adventure.text.JoinConfiguration;
// import net.kyori.adventure.text.TextComponent;
// import net.kyori.adventure.text.format.NamedTextColor;

// import org.bukkit.entity.Player;
// import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
// import org.unitedlands.quarters.api.manager.QuarterManager;
// import org.unitedlands.quarters.object.entity.Quarter;
// import org.unitedlands.quarters.object.state.QuarterType;

// import java.util.ArrayList;
// import java.util.HashMap;
// import java.util.List;
// import java.util.Map;

/**
 * This class listens for Towny status screen events to add info about Quarters to them
 */
public class StatusScreenListener implements Listener {

    // @EventHandler
    // public void onCitizenStatusScreen(ResidentStatusScreenEvent event) {
    //     QuarterManager qm = QuarterManager.getInstance();
    //     Player player = event.getResident().getPlayer();
    //     if (player == null) return;

    //     List<Quarter> quarters = qm.getQuarters(player);
    //     if (quarters.isEmpty()) return;

    //     TextComponent.Builder builder = Component.text();
    //     builder.append(Component.text("Quarters: ", NamedTextColor.DARK_GREEN));
    //     builder.append(Component.text(quarters.size(), NamedTextColor.GREEN));

    //     event.getStatusScreen().addComponentOf("Quarters_resident_quarter_count", builder.build());
    // }

    // @EventHandler
    // public void onTownStatusScreen(TownStatusScreenEvent event) {
    //     Town town = event.getSettlement();

    //     List<Quarter> quarters = QuarterManager.getInstance().getQuarters(town);
    //     if (quarters.isEmpty()) return;

    //     Map<QuarterType, Integer> numOfTypes = new HashMap<>();
    //     for (Quarter quarter : quarters) {
    //         QuarterType type = quarter.getType();
    //         int num = numOfTypes.getOrDefault(type, 0);

    //         numOfTypes.put(type, num + 1);
    //     }

    //     TextComponent.Builder builder = Component.text();
    //     builder.append(Component.text("[", NamedTextColor.GRAY));
    //     builder.append(Component.text("Quarters", NamedTextColor.GREEN));
    //     builder.append(Component.text("]", NamedTextColor.GRAY));

    //     List<Component> hoverComponents = new ArrayList<>();
    //     for (Map.Entry<QuarterType, Integer> entry : numOfTypes.entrySet()) {
    //         hoverComponents.add(Component.text(
    //                 entry.getKey().getCommonName() + ": ", NamedTextColor.DARK_GREEN)
    //                 .append(Component.text(entry.getValue(), NamedTextColor.GREEN))
    //         );
    //     }

    //     Component hover = Component.join(JoinConfiguration.newlines(), hoverComponents);

    //     builder.hoverEvent(hover);

    //     event.getStatusScreen().addComponentOf("Quarters_town_quarter_counts", builder.build());
    // }
}
