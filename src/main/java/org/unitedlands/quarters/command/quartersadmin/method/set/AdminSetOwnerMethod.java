package org.unitedlands.quarters.command.quartersadmin.method.set;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;

public class AdminSetOwnerMethod extends CommandMethod {

    public AdminSetOwnerMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quartersadmin.set.owner");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(getArgOrThrow(0, "general-errors.missing-argument"));
        if (citizen == null) throw new CommandMethodException("general-errors.player-not-found");

        if (!quarter.isEmbassy() && !quarter.getSettlement().hasCitizen(citizen)) throw new CommandMethodException("player.set.owner.not-eligible");

        quarter.setOwner(citizen.getUuid());
        quarter.save();

        QuartersMessaging.send(player, "player.set.owner.success", citizen.getName());
    }
}
