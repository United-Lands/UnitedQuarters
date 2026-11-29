package org.unitedlands.quarters.command.quartersadmin.method;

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

public class AdminSellMethod extends CommandMethod {

    public AdminSellMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quartersadmin.sell");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        Settlement settlement = quarter.getSettlement();

        String arg = getArgOrNull(0);
        if (arg == null) {
            double defaultSellPrice = SettlementMetadataManager.getInstance().getDefaultSellPrice(settlement);
            String formatted = UnitedLandsEconomyManager.instance().format(defaultSellPrice);

            quarter.setPrice(defaultSellPrice);
            quarter.save();

            QuartersMessaging.sendSuccessMessage(player, "This quarter is now for sale for " + formatted);
            return;
        }

        if (arg.equalsIgnoreCase("cancel")) {
            if (!quarter.isForSale()) throw new CommandMethodException("This quarter is not for sale");

            quarter.setPrice(null);
            quarter.save();

            QuartersMessaging.sendSuccessMessage(player, "This quarter is no longer for sale");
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
    }
}
