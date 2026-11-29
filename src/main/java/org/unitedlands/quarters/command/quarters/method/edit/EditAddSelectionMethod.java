package org.unitedlands.quarters.command.quarters.method.edit;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.ConfigManager;
import org.unitedlands.quarters.api.manager.SelectionManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Cuboid;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.quarters.object.state.CuboidValidity;

import java.util.List;

public class EditAddSelectionMethod extends CommandMethod {

    public EditAddSelectionMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.edit.addselection", true);
    }

    @SuppressWarnings("incomplete-switch")
    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        if (!quarter.isPlayerInSettlement(player)) throw new CommandMethodException("general-errors.quarter-not-in-your-settlement");

        SelectionManager sm = SelectionManager.getInstance();

        List<Cuboid> cuboids = sm.getCuboidsOrSelectionAsCuboid(player);
        if (cuboids.isEmpty()) throw new CommandMethodException("general-errors.no-selection");

        for (Cuboid cuboid : cuboids) {
            CuboidValidity validity = cuboid.checkValidity();
            switch (validity) {
                case CONTAINS_WILDERNESS -> throw new CommandMethodException("player.edit.addselection.contains-wilderness");
                case INTERSECTS -> throw new CommandMethodException("player.edit.addselection.intersects");
                case SPANS_MULTIPLE_SETTLEMENTS -> throw new CommandMethodException("player.edit.addselection.spans-multiple-settlements");
            }
        }

        List<Cuboid> currentCuboids = quarter.getCuboids();

        int maxCuboids = ConfigManager.getMaxCuboidsPerQuarter();
        if (maxCuboids > -1 && cuboids.size() + currentCuboids.size() >= maxCuboids) throw new CommandMethodException("player.selection.add.cuboid-limit", maxCuboids);

        cuboids.addAll(currentCuboids);
        quarter.setCuboids(cuboids);
        quarter.save();

        sm.clearSelection(player);
        sm.clearCuboids(player);

        QuartersMessaging.send(player, "player.edit.addselection.success");
        QuartersMessaging.sendCommandFeedbackToSettlement(quarter.getSettlement(), player, quarter.getFirstCornerOfFirstCuboid(), "player.edit.addselection.feedback", cuboids.size()); // TODO: fix num cuboids added being wrong
    }
}
