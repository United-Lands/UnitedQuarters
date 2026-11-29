package org.unitedlands.quarters.command.quarters.method;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.quarters.object.wrapper.StringConstants;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;


public class UnclaimMethod extends CommandMethod {

    public UnclaimMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.unclaim");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        Citizen resident = UnitedLandsDataManager.instance().getCitizen(player);
        if (resident == null) return;

        if (!quarter.isResidentOwner(resident)) throw new CommandMethodException(StringConstants.YOU_DO_NOT_OWN_THIS_QUARTER);

        quarter.setOwner(null);
        quarter.save();

        QuartersMessaging.sendSuccessMessage(player, "You have successfully unclaimed this quarter");
    }
}
