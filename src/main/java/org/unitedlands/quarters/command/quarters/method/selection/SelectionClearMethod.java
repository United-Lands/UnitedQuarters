package org.unitedlands.quarters.command.quarters.method.selection;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.SelectionManager;
import org.unitedlands.quarters.object.base.CommandMethod;

public class SelectionClearMethod extends CommandMethod {

    public SelectionClearMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.selection.clear");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        SelectionManager sm = SelectionManager.getInstance();

        sm.clearSelection(player);
        sm.clearCuboids(player);

        QuartersMessaging.sendSuccessMessage(player, "Selection cleared");
    }
}
