package org.unitedlands.quarters.command.quartersadmin.method.set;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.quarters.object.wrapper.StringConstants;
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

        Citizen resident = UnitedLandsDataManager.instance().getCitizen(getArgOrThrow(0, StringConstants.A_REQUIRED_ARGUMENT_WAS_NOT_PROVIDED));
        if (resident == null) throw new CommandMethodException(StringConstants.SPECIFIED_PLAYER_DOES_NOT_EXIST);

        if (!quarter.isEmbassy() && !quarter.getSettlement().hasCitizen(resident)) throw new CommandMethodException(StringConstants.SPECIFIED_PLAYER_COULD_NOT_BE_SET_AS_OWNER);

        quarter.setOwner(resident.getUuid());
        quarter.save();

        QuartersMessaging.sendSuccessMessage(player, "Successfully set this quarter's owner to " + resident.getName());
    }
}
