package org.unitedlands.quarters.api.manager;

import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.util.BoundingBox;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.unitedlands.quarters.object.entity.Cuboid;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.classes.Coordinates;
import org.unitedlands.unitedlands.classes.Country;
import org.unitedlands.unitedlands.classes.Settlement;
import org.unitedlands.unitedlands.classes.SettlementChunk;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

public final class QuarterManager {

    private static QuarterManager instance;

    private Map<Settlement, List<Quarter>> quartersCache = new HashMap<>();

    private QuarterManager() {
    }

    public static QuarterManager getInstance() {
        if (instance == null)
            instance = new QuarterManager();
        return instance;
    }

    /**
     * @return The quarter at the specified location or null if there is none
     */
    public @Nullable Quarter getQuarter(@NotNull Location location) {
        Settlement settlement = UnitedLandsDataManager.instance().getSettlement(location);
        if (settlement == null)
            return null;

        List<Quarter> quarters = getQuarters(settlement);
        if (quarters.isEmpty())
            return null;

        for (Quarter quarter : quarters) {
            if (quarter.isLocationInsideBounds(location))
                return quarter;
        }

        return null;
    }

    /**
     * @return The quarter at the specified block or null if there is none
     */
    public @Nullable Quarter getQuarter(@NotNull Block block) {
        return getQuarter(block.getLocation());
    }

    /**
     * @return The quarter with the specified UUID or null if it does not exist
     */
    public @Nullable Quarter getQuarter(UUID uuid) {
        for (Quarter quarter : getAllQuarters()) {
            if (quarter.getUUID().equals(uuid))
                return quarter;
        }

        return null;
    }

    /**
     * @return Every single currently registered quarter
     */
    public List<Quarter> getAllQuarters() {
        List<Quarter> quarters = new CopyOnWriteArrayList<>();

        for (Settlement settlement : UnitedLandsDataManager.instance().getSettlements()) {
            List<Quarter> currentSettlementQuarterList = getQuarters(settlement);
            quarters.addAll(currentSettlementQuarterList);
        }

        return quarters;
    }

    /**
     * @return True if there is at least one quarter defined within the specified
     *         settlement
     */
    public boolean hasQuarter(@NotNull Settlement settlement) {
        return !getQuarters(settlement).isEmpty();
    }

    /**
     * @return A list of all quarters in the specified settlement
     */
    public List<Quarter> getQuarters(@NotNull Settlement settlement) {
        if (!quartersCache.containsKey(settlement)) {
            var quartersFromMetaData = SettlementMetadataManager.getInstance().getQuarterList(settlement);
            if (quartersFromMetaData != null && !quartersFromMetaData.isEmpty()) {
                quartersCache.put(settlement, quartersFromMetaData);
            } else {
                quartersCache.put(settlement, new ArrayList<>());
            }
        }
        return quartersCache.get(settlement);
    }

    /**
     * Used to add or remove quarters from a settlement
     */
    public void setQuarters(@NotNull Settlement settlement, List<Quarter> quarters) {
        quartersCache.put(settlement, quarters);
        SettlementMetadataManager.getInstance().setQuarterList(settlement, quarters);
    }

    /**
     * @return True if there is at least one quarter defined within the specified
     *         country
     */
    public boolean hasQuarter(@NotNull Country country) {
        return !getQuarters(country).isEmpty();
    }

    /**
     * @return A list of all quarters in the specified country
     */
    public List<Quarter> getQuarters(@NotNull Country country) {
        List<Quarter> quarters = new CopyOnWriteArrayList<>();

        for (Settlement settlement : country.getSettlements()) {
            quarters.addAll(getQuarters(settlement));
        }

        return quarters;
    }

    /**
     * @return True if the player owns at least one quarter
     */
    public boolean hasQuarter(@NotNull OfflinePlayer player) {
        return !getQuarters(player).isEmpty();
    }

    /**
     * @return A list of all quarters owned by the specified player
     */
    public List<Quarter> getQuarters(@NotNull OfflinePlayer player) {
        List<Quarter> quarters = new CopyOnWriteArrayList<>();

        for (Quarter quarter : getAllQuarters()) {
            if (player.getUniqueId().equals(quarter.getOwner()))
                quarters.add(quarter);
        }

        return quarters;
    }

    /**
     * @return True if there is a quarter that intersects with this settlement chunk
     */
    public boolean hasQuarter(@NotNull SettlementChunk settlementChunk) {
        return !getQuarters(settlementChunk).isEmpty();
    }

    /**
     * @return Every quarter that intersects with this settlement chunk
     */
    public List<Quarter> getQuarters(@NotNull SettlementChunk settlementChunk) {
        return getQuarters(settlementChunk.getCoordinates());
    }

    /**
     * @return True if there is a quarter that intersects with these chunk coordinates
     */
    public boolean hasQuarter(@NotNull Coordinates chunkCoordinates) {
        return !getQuarters(chunkCoordinates).isEmpty();
    }

    /**
     * @return Every quarter that intersects with these chunk coordinates
     */
    public List<Quarter> getQuarters(@NotNull Coordinates chunkCoordinates) {
        List<Quarter> quarters = new CopyOnWriteArrayList<>();

        Settlement settlement = UnitedLandsDataManager.instance().getSettlement(chunkCoordinates);
        if (settlement == null)
            return quarters;

        BoundingBox chunkBounding = chunkCoordinates.getBoundingBox();
        for (Quarter quarter : getQuarters(settlement)) {
            if (quarter.intersectsWith(chunkBounding))
                quarters.add(quarter);
        }

        return quarters;
    }

    /**
     * @return True if the specified player is inside a quarter
     */
    public boolean isPlayerInQuarter(Player player) {
        Location location = player.getLocation();
        Settlement settlement = UnitedLandsDataManager.instance().getSettlement(location);
        if (settlement == null)
            return false;

        List<Quarter> quarters = getQuarters(settlement);
        if (quarters.isEmpty())
            return false;

        for (Quarter quarter : quarters) {
            for (Cuboid cuboid : quarter.getCuboids()) {
                if (cuboid.isLocationInsideBounds(location))
                    return true;
            }
        }

        return false;
    }

    /**
     * This will measure distance using {@link Quarter#getDistanceFrom(Location)}
     * 
     * @param location The location to find quarters near
     * @param radius   The maximum radius to get quarters in
     * @return Every quarter in the specified area within that radius
     */
    public List<Quarter> getQuartersNear(@NotNull Location location, double radius) {
        List<Quarter> quarters = new CopyOnWriteArrayList<>();

        for (Quarter quarter : getAllQuarters()) {
            if (quarter.getDistanceFrom(location) <= radius)
                quarters.add(quarter);
        }

        return quarters;
    }

    /**
     * @param location The location you want to sort from, if this position is not
     *                 in a settlement the result will always be an empty list
     * @return All quarters in the settlement at the specified location sorted from lowest
     *         to highest distance
     */
    public List<Quarter> getQuartersInSettlementSortedByDistance(@NotNull Location location) {
        Settlement settlement = UnitedLandsDataManager.instance().getSettlement(location);
        if (settlement == null)
            return new CopyOnWriteArrayList<>();

        return getQuarters(settlement).stream()
                .sorted(Comparator.comparingDouble(quarter -> quarter.getDistanceFrom(location)))
                .toList();
    }

    /**
     * @return True if particles should be drawn for this player given the server
     *         config, the player's own settings and the item they are holding
     */
    public boolean shouldRenderOutlinesForPlayer(Player player) {
        if (!ConfigManager.areParticlesEnabled())
            return false;

        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(player);
        if (citizen == null)
            return false;

        if (CitizenMetadataManager.getInstance().hasConstantOutlines(citizen)
                && ConfigManager.areConstantParticleOutlinesAllowed())
            return true;

        return player.getInventory().getItemInMainHand().getType().equals(ConfigManager.getWandMaterial());
    }
}
