package org.unitedlands.quarters.command.quarters.method;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.SettlementMetadataManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.quarters.object.wrapper.StringConstants;
import org.unitedlands.unitedlands.classes.Settlement;
import org.unitedlands.unitedlands.managers.UnitedLandsEconomyManager;

public class SellMethod extends CommandMethod {

    public SellMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.sell", true);
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        if (!quarter.isPlayerInSettlement(player)) throw new CommandMethodException(StringConstants.THIS_QUARTER_IS_NOT_PART_OF_YOUR_SETTLEMENT);
        Settlement settlement = quarter.getSettlement();

        String arg = getArgOrNull(0);
        if (arg == null) {
            double defaultSellPrice = SettlementMetadataManager.getInstance().getDefaultSellPrice(settlement);
            String formatted = UnitedLandsEconomyManager.instance().format(defaultSellPrice);

            quarter.setPrice(defaultSellPrice);
            quarter.save();

            QuartersMessaging.sendSuccessMessage(player, "This quarter is now for sale for " + formatted);
            QuartersMessaging.sendCommandFeedbackToSettlement(settlement, player, "has set a quarter for sale for " + formatted, player.getLocation());
            return;
        }

        if (arg.equalsIgnoreCase("cancel")) {
            if (!quarter.isForSale()) throw new CommandMethodException("This quarter is not for sale");

            quarter.setPrice(null);
            quarter.save();

            QuartersMessaging.sendSuccessMessage(player, "This quarter is no longer for sale");
            QuartersMessaging.sendCommandFeedbackToSettlement(settlement, player, "has set a quarter not for sale", player.getLocation());
            return;
        }

        double price;
        try {
            price = Double.parseDouble(arg);
        } catch (NumberFormatException e) {
            throw new CommandMethodException(StringConstants.A_PROVIDED_ARGUMENT_WAS_INVALID + arg);
        }

        if (price < 0) throw new CommandMethodException("Price must be greater than or equal to 0");

        String formatted = UnitedLandsEconomyManager.instance().format(price);

        quarter.setPrice(price);
        quarter.save();

        QuartersMessaging.sendSuccessMessage(player, "This quarter is now for sale for " + formatted);
        QuartersMessaging.sendCommandFeedbackToSettlement(settlement, player, "has set a quarter for sale for " + formatted, player.getLocation());
    }
}
