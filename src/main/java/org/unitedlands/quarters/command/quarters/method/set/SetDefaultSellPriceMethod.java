package org.unitedlands.quarters.command.quarters.method.set;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.SettlementMetadataManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.quarters.object.wrapper.StringConstants;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.classes.Settlement;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;

public class SetDefaultSellPriceMethod extends CommandMethod {

    public SetDefaultSellPriceMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.set.defaultsellprice", true);
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();

        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(player);
        if (citizen == null) return;

        Settlement settlement = citizen.getSettlement();
        if (settlement == null) throw new CommandMethodException(StringConstants.YOU_ARE_NOT_PART_OF_A_SETTLEMENT);

        double price = Double.parseDouble(getArgOrThrow(0, "You did not specify a price"));
        if (price < 0) throw new CommandMethodException("Price must be greater than or equal to 0");

        SettlementMetadataManager.getInstance().setDefaultSellPrice(settlement, price);

        QuartersMessaging.sendSuccessMessage(player, "Successfully changed the default quarter sale price of " + settlement.getName() + " to " + price);
        QuartersMessaging.sendCommandFeedbackToSettlement(settlement, player, "has changed the default quarter sale price of " + settlement.getName() + " to " + price, null);
    }
}
