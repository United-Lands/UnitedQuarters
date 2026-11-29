package org.unitedlands.quarters.command.quarters.method.toggle;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.ResidentMetadataManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;

public class ToggleConstantOutlinesMethod extends CommandMethod {

    public ToggleConstantOutlinesMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.toggle.constantoutlines");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();

        Citizen resident = UnitedLandsDataManager.instance().getCitizen(player);
        if (resident == null) return;

        ResidentMetadataManager rmm = ResidentMetadataManager.getInstance();
        boolean hasConstantOutlines = rmm.hasConstantOutlines(resident);

        rmm.setHasConstantOutlines(resident, !hasConstantOutlines);

        if (hasConstantOutlines) {
            QuartersMessaging.sendSuccessMessage(player, "Successfully disabled constant particle outlines");
        } else {
            QuartersMessaging.sendSuccessMessage(player, "Successfully enabled constant particle outlines");
        }
    }
}
