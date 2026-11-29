package org.unitedlands.quarters.command.quarters.method.selection;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.SelectionManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Cuboid;

import java.util.List;

public class SelectionRemoveMethod extends CommandMethod {

    public SelectionRemoveMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.selection.remove");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        List<Cuboid> cuboids = SelectionManager.getInstance().getCuboids(player);

        for (Cuboid cuboid : cuboids) {
            if (cuboid.getPlayersInsideBounds().contains(player)) {
                cuboids.remove(cuboid);
                QuartersMessaging.sendSuccessMessage(player, "Successfully removed the cuboid you are standing in from the selection");
                return;
            }
        }

        QuartersMessaging.sendErrorMessage(player, "Could not find any cuboid at your location to remove");
    }
}
