package org.unitedlands.quarters.command.quarters.method;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.classes.Confirmation;
import org.unitedlands.unitedlands.classes.BankRecordTransactionType;
import org.unitedlands.unitedlands.managers.UnitedLandsEconomyManager;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;

public class ClaimMethod extends CommandMethod {

    public ClaimMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.claim");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();

        Quarter quarter = getQuarterAtPlayerOrByUUIDOrThrow(player, getArgOrNull(0));

        Citizen resident = UnitedLandsDataManager.instance().getCitizen(player);
        if (resident == null) return;

        canResidentClaimQuarter(resident, quarter);

        sendClaimConfirmation(resident, quarter);
    }

    private void canResidentClaimQuarter(Citizen resident, Quarter quarter) {
        Double price = quarter.getPrice();
        if (price == null) throw new CommandMethodException("This quarter is not for sale");

        if (quarter.isResidentOwner(resident)) throw new CommandMethodException("You already own this quarter");

        if (!quarter.isEmbassy() && !quarter.getSettlement().equals(resident.getSettlement())) throw new CommandMethodException("You cannot buy this quarter as it is not an embassy and it is not part of your town");

        if (!UnitedLandsEconomyManager.instance().has(resident.getUuid() , price)) throw new CommandMethodException("You do not have sufficient funds to buy this quarter");
    }

    private void sendClaimConfirmation(Citizen resident, Quarter quarter) {
        Double currentPrice = quarter.getPrice();
        if (currentPrice == null) return; // This should never happen given prior state

        Player player = resident.getPlayer().getPlayer();
        if (player == null) return;

        String formattedPrice = UnitedLandsEconomyManager.instance().format(currentPrice);

        if (currentPrice > 0) {

            Confirmation confirmation = new Confirmation("claim-quarter");
            confirmation.setRunnable(() -> {
                try {
                    canResidentClaimQuarter(resident, quarter);
                    if (!currentPrice.equals(quarter.getPrice())) throw new CommandMethodException("Failed to buy this quarter as its price has changed");
                } catch (CommandMethodException e) {
                    QuartersMessaging.sendErrorMessage(player, e.getMessage());
                    return;
                }

                String reason = "Quarter " + quarter.getUUID() + " sale";

                if (!UnitedLandsEconomyManager.instance().withdraw(player.getUniqueId(), currentPrice, BankRecordTransactionType.PURCHASE, reason)) {
                    QuartersMessaging.sendErrorMessage(player, "Failed to withdraw the purchase price from your account");
                    return;
                }
                UnitedLandsEconomyManager.instance().deposit(quarter.getSettlement().getUuid(), currentPrice, BankRecordTransactionType.PURCHASE, reason);

                changeOwnerAndSave(quarter, resident);

                QuartersMessaging.sendSuccessMessage(player, "You are now the owner of this quarter");
                QuartersMessaging.sendCommandFeedbackToTown(quarter.getSettlement(), player, "has claimed a quarter for " + formattedPrice, player.getLocation());
            })
            .setTitle("Purchasing this quarter will cost " + formattedPrice + ", are you sure you want to purchase it?")
            .setSender(player)
            .setReceiver(player)
            .send();
        } else {
            changeOwnerAndSave(quarter, resident);

            QuartersMessaging.sendSuccessMessage(player, "You are now the owner of this quarter");
            QuartersMessaging.sendCommandFeedbackToTown(quarter.getSettlement(), player, "has claimed a quarter", player.getLocation());
        }
    }

    private void changeOwnerAndSave(Quarter quarter, Citizen resident) {
        quarter.setOwner(resident.getUuid());
        quarter.setPrice(null);
        quarter.save();
    }
}
