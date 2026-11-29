package org.unitedlands.quarters.command.quarters.method.selection;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.ConfigManager;
import org.unitedlands.quarters.api.manager.SelectionManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Cuboid;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.quarters.object.state.CuboidValidity;
import org.unitedlands.quarters.object.wrapper.CuboidSelection;

import java.util.List;

public class SelectionAddMethod extends CommandMethod {

    public SelectionAddMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.selection.add");
    }

    @SuppressWarnings("incomplete-switch")
    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        SelectionManager sm = SelectionManager.getInstance();

        CuboidSelection selection = sm.getSelection(player);
        Cuboid newCuboid = selection.getCuboid();
        if (newCuboid == null) throw new CommandMethodException("You must select two valid positions using the Quarters wand, or by using /quarters pos");

        List<Cuboid> cuboids = sm.getCuboids(player);
        int maxCuboids = ConfigManager.getMaxCuboidsPerQuarter();
        if (maxCuboids > -1 && cuboids.size() == maxCuboids) throw new CommandMethodException("Selection could not be added as it will exceed the configured cuboid limit of " + maxCuboids);

        CuboidValidity validity = newCuboid.checkValidity();
        switch (validity) {
            case CONTAINS_WILDERNESS -> throw new CommandMethodException("Failed to add cuboid as it contains wilderness");
            case INTERSECTS -> throw new CommandMethodException("Failed to add cuboid as it intersects with a pre-existing quarter");
            case SPANS_MULTIPLE_SETTLEMENTS -> throw new CommandMethodException("Failed to add cuboid as it spans multiple towns");
            case OUTSIDE_WORLD_BOUNDS -> throw new CommandMethodException("Failed to add cuboid as it is outside of this world's maximum or minimum height");
            case TOO_LARGE -> throw new CommandMethodException("Failed to add cuboid as it is too large");
        }

        for (Cuboid addedCuboid : cuboids) {
            if (newCuboid.intersectsWith(addedCuboid)) throw new CommandMethodException("Could not add the current selection as it intersects with a cuboid that has already been added");
        }

        sm.clearSelection(player);

        cuboids.add(newCuboid);
        sm.setCuboids(player, cuboids);

        QuartersMessaging.sendSuccessMessage(player, "Successfully added cuboid to selection");
    }
}
