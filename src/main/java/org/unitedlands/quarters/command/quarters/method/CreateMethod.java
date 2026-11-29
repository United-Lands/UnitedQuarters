package org.unitedlands.quarters.command.quarters.method;

import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.ConfigManager;
import org.unitedlands.quarters.api.manager.QuarterManager;
import org.unitedlands.quarters.api.manager.SelectionManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Cuboid;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.quarters.object.state.CuboidValidity;
import org.unitedlands.quarters.object.wrapper.StringConstants;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.classes.Settlement;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;

import java.util.List;

public class CreateMethod extends CommandMethod {

    public CreateMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.create", true);
    }

    @SuppressWarnings("incomplete-switch")
    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();

        SelectionManager sm = SelectionManager.getInstance();

        List<Cuboid> cuboids = sm.getCuboidsOrSelectionAsCuboid(player);
        if (cuboids.isEmpty()) throw new CommandMethodException(StringConstants.YOU_HAVE_NOT_SELECTED_ANY_AREAS);

        Settlement settlement = UnitedLandsDataManager.instance().getSettlement(cuboids.get(0).getCornerOne());
        if (settlement == null) throw new CommandMethodException("Could not resolve a town from the first selected position");

        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(player);
        if (!settlement.hasCitizen(citizen)) throw new CommandMethodException("You are not part of this town, you can only make quarters in your own town");

        for (Cuboid cuboid : cuboids) {
            CuboidValidity validity = cuboid.checkValidity();
            switch (validity) {
                case CONTAINS_WILDERNESS -> throw new CommandMethodException("Failed to create quarter as it contains wilderness");
                case INTERSECTS -> throw new CommandMethodException("Failed to create quarter as it intersects with a pre-existing quarter");
                case SPANS_MULTIPLE_SETTLEMENTS -> throw new CommandMethodException("Failed to create quarter as it spans multiple towns");
                case OUTSIDE_WORLD_BOUNDS -> throw new CommandMethodException("Failed to create quarter as it outside of this world's maximum or minimum height");
                case TOO_LARGE -> throw new CommandMethodException("Failed to create quarter as at least one of its cuboids is too large");
            }
        }

        List<Quarter> quarterList = QuarterManager.getInstance().getQuarters(settlement);
        int maxQuarters = ConfigManager.getMaxQuartersPerSettlement();
        if (maxQuarters > -1 && quarterList.size() == maxQuarters) throw new CommandMethodException("Selected quarter could not be created as " + settlement.getName() + " will exceed the configured quarter limit of " + maxQuarters);

        Quarter quarter = new Quarter(settlement, cuboids, player.getUniqueId());

        int maxVolume = ConfigManager.getMaxQuarterVolume();
        if (maxVolume > -1 && quarter.getVolume() > maxVolume) throw new CommandMethodException("This quarter is too large, the max configured volume is " + maxVolume + " blocks");

        quarter.save();

        QuartersMessaging.sendSuccessMessage(player, "Selected quarter has been successfully created");

        Location location = quarter.getFirstCornerOfFirstCuboid();

        sm.clearSelection(player);
        sm.clearCuboids(player);

        QuartersMessaging.sendCommandFeedbackToSettlement(settlement, player, "has created a quarter", location);
    }
}
