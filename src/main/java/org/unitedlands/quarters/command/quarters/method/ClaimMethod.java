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

        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(player);
        if (citizen == null) return;

        canCitizenClaimQuarter(citizen, quarter);

        sendClaimConfirmation(citizen, quarter);
    }

    private void canCitizenClaimQuarter(Citizen citizen, Quarter quarter) {
        Double price = quarter.getPrice();
        if (price == null) throw new CommandMethodException("general-errors.not-for-sale");

        if (quarter.isCitizenOwner(citizen)) throw new CommandMethodException("player.claim.already-owner");

        if (!quarter.isEmbassy() && !quarter.getSettlement().equals(citizen.getSettlement())) throw new CommandMethodException("player.claim.not-eligible");

        if (!UnitedLandsEconomyManager.instance().has(citizen.getUuid() , price)) throw new CommandMethodException("player.claim.insufficient-funds");
    }

    private void sendClaimConfirmation(Citizen citizen, Quarter quarter) {
        Double currentPrice = quarter.getPrice();
        if (currentPrice == null) return; // This should never happen given prior state

        Player player = citizen.getPlayer().getPlayer();
        if (player == null) return;

        String formattedPrice = UnitedLandsEconomyManager.instance().format(currentPrice);

        if (currentPrice > 0) {

            Confirmation confirmation = new Confirmation("claim-quarter");
            confirmation.setRunnable(() -> {
                try {
                    canCitizenClaimQuarter(citizen, quarter);
                    if (!currentPrice.equals(quarter.getPrice())) throw new CommandMethodException("player.claim.price-changed");
                } catch (CommandMethodException e) {
                    QuartersMessaging.send(player, e.getKey(), e.getValues());
                    return;
                }

                String reason = "Quarter " + quarter.getUUID() + " sale";

                if (!UnitedLandsEconomyManager.instance().withdraw(player.getUniqueId(), currentPrice, BankRecordTransactionType.PURCHASE, reason)) {
                    QuartersMessaging.send(player, "player.claim.withdraw-failed");
                    return;
                }
                UnitedLandsEconomyManager.instance().deposit(quarter.getSettlement().getUuid(), currentPrice, BankRecordTransactionType.PURCHASE, reason);

                changeOwnerAndSave(quarter, citizen);

                QuartersMessaging.send(player, "player.claim.success");
                QuartersMessaging.sendCommandFeedbackToSettlement(quarter.getSettlement(), player, player.getLocation(), "player.claim.feedback-paid", formattedPrice);
            })
            .setTitle(QuartersMessaging.get(player, "player.claim.confirm", formattedPrice))
            .setSender(player)
            .setReceiver(player)
            .send();
        } else {
            changeOwnerAndSave(quarter, citizen);

            QuartersMessaging.send(player, "player.claim.success");
            QuartersMessaging.sendCommandFeedbackToSettlement(quarter.getSettlement(), player, player.getLocation(), "player.claim.feedback");
        }
    }

    private void changeOwnerAndSave(Quarter quarter, Citizen citizen) {
        quarter.setOwner(citizen.getUuid());
        quarter.setPrice(null);
        quarter.save();
    }
}
