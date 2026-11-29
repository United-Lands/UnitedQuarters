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
        if (newCuboid == null) throw new CommandMethodException("player.selection.add.no-positions");

        List<Cuboid> cuboids = sm.getCuboids(player);
        int maxCuboids = ConfigManager.getMaxCuboidsPerQuarter();
        if (maxCuboids > -1 && cuboids.size() == maxCuboids) throw new CommandMethodException("player.selection.add.cuboid-limit", maxCuboids);

        CuboidValidity validity = newCuboid.checkValidity();
        switch (validity) {
            case CONTAINS_WILDERNESS -> throw new CommandMethodException("player.selection.add.contains-wilderness");
            case INTERSECTS -> throw new CommandMethodException("player.selection.add.intersects");
            case SPANS_MULTIPLE_SETTLEMENTS -> throw new CommandMethodException("player.selection.add.spans-multiple-settlements");
            case OUTSIDE_WORLD_BOUNDS -> throw new CommandMethodException("player.selection.add.outside-world-bounds");
            case TOO_LARGE -> throw new CommandMethodException("player.selection.add.too-large");
        }

        for (Cuboid addedCuboid : cuboids) {
            if (newCuboid.intersectsWith(addedCuboid)) throw new CommandMethodException("player.selection.add.intersects-selection");
        }

        sm.clearSelection(player);

        cuboids.add(newCuboid);
        sm.setCuboids(player, cuboids);

        QuartersMessaging.send(player, "player.selection.add.success");
    }
}
