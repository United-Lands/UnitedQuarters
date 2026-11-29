package org.unitedlands.quarters.command.quarters.method.set;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.quarters.object.wrapper.StringConstants;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;

public class SetOwnerMethod extends CommandMethod {

    public SetOwnerMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.set.owner", true);
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        if (!quarter.isPlayerInSettlement(player)) throw new CommandMethodException(StringConstants.THIS_QUARTER_IS_NOT_PART_OF_YOUR_SETTLEMENT);

        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(getArgOrThrow(0, StringConstants.A_REQUIRED_ARGUMENT_WAS_NOT_PROVIDED));
        if (citizen == null) throw new CommandMethodException(StringConstants.SPECIFIED_PLAYER_DOES_NOT_EXIST);

        if (!quarter.isEmbassy() && !quarter.getSettlement().hasCitizen(citizen)) throw new CommandMethodException(StringConstants.SPECIFIED_PLAYER_COULD_NOT_BE_SET_AS_OWNER);

        quarter.setOwner(citizen.getUuid());
        quarter.save();

        QuartersMessaging.sendSuccessMessage(player, "Successfully set this quarter's owner to " + citizen.getName());
        QuartersMessaging.sendCommandFeedbackToSettlement(quarter.getSettlement(), player, "has set a quarter's owner to " + citizen.getName(), player.getLocation());
        if (citizen.getPlayer() != null) QuartersMessaging.sendInfoMessage(citizen.getPlayer().getPlayer(), "You have been set as the owner of a quarter", player.getLocation());
    }
}
