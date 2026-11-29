package org.unitedlands.quarters.command.quarters.method;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.SettlementMetadataManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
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

        if (!quarter.isPlayerInSettlement(player)) throw new CommandMethodException("general-errors.quarter-not-in-your-settlement");
        Settlement settlement = quarter.getSettlement();

        String arg = getArgOrNull(0);
        if (arg == null) {
            double defaultSellPrice = SettlementMetadataManager.getInstance().getDefaultSellPrice(settlement);
            String formatted = UnitedLandsEconomyManager.instance().format(defaultSellPrice);

            quarter.setPrice(defaultSellPrice);
            quarter.save();

            QuartersMessaging.send(player, "player.sell.success", formatted);
            QuartersMessaging.sendCommandFeedbackToSettlement(settlement, player, player.getLocation(), "player.sell.feedback", formatted);
            return;
        }

        if (arg.equalsIgnoreCase("cancel")) {
            if (!quarter.isForSale()) throw new CommandMethodException("general-errors.not-for-sale");

            quarter.setPrice(null);
            quarter.save();

            QuartersMessaging.send(player, "player.sell.cancel.success");
            QuartersMessaging.sendCommandFeedbackToSettlement(settlement, player, player.getLocation(), "player.sell.cancel.feedback");
            return;
        }

        double price;
        try {
            price = Double.parseDouble(arg);
        } catch (NumberFormatException e) {
            throw new CommandMethodException("general-errors.invalid-argument", QuartersMessaging.escape(arg));
        }

        if (price < 0) throw new CommandMethodException("general-errors.price-negative");

        String formatted = UnitedLandsEconomyManager.instance().format(price);

        quarter.setPrice(price);
        quarter.save();

        QuartersMessaging.send(player, "player.sell.success", formatted);
        QuartersMessaging.sendCommandFeedbackToSettlement(settlement, player, player.getLocation(), "player.sell.feedback", formatted);
    }
}
