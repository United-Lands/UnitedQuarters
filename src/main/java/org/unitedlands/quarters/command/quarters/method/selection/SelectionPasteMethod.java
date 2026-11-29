package org.unitedlands.quarters.command.quarters.method.selection;

import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.SelectionManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Cuboid;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.quarters.object.state.CuboidValidity;

import java.util.ArrayList;
import java.util.List;

public class SelectionPasteMethod extends CommandMethod {

    public SelectionPasteMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.selection.paste");
    }

    @SuppressWarnings("incomplete-switch")
    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();

        List<Cuboid> vectors = SelectionCopyMethod.SELECTION_VECTOR_MAP.get(player.getUniqueId());
        if (vectors == null) throw new CommandMethodException("player.selection.paste.no-clipboard");

        Location location = player.getLocation();

        List<Cuboid> toPaste = new ArrayList<>();
        for (Cuboid vector : vectors) {
            Cuboid addCuboid = vector.add(location);
            toPaste.add(addCuboid);
        }

        SelectionManager sm = SelectionManager.getInstance();
        List<Cuboid> currentCuboids = sm.getCuboids(player);

        for (Cuboid cuboidToPaste : toPaste) {
            CuboidValidity validity = cuboidToPaste.checkValidity();
            switch (validity) {
                case CONTAINS_WILDERNESS -> throw new CommandMethodException("player.selection.paste.contains-wilderness");
                case INTERSECTS -> throw new CommandMethodException("player.selection.paste.intersects");
                case SPANS_MULTIPLE_SETTLEMENTS -> throw new CommandMethodException("player.selection.paste.spans-multiple-settlements");
                case OUTSIDE_WORLD_BOUNDS -> throw new CommandMethodException("player.selection.paste.outside-world-bounds");
            }

            for (Cuboid currentCuboid : currentCuboids) {
                if (cuboidToPaste.intersectsWith(currentCuboid)) throw new CommandMethodException("player.selection.paste.intersects-selection");
            }
        }

        currentCuboids.addAll(toPaste);
        sm.setCuboids(player, currentCuboids);

        QuartersMessaging.send(player, "player.selection.paste.success");
    }
}
