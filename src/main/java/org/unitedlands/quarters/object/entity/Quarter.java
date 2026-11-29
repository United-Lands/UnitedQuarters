package org.unitedlands.quarters.object.entity;

import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.util.BoundingBox;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.unitedlands.quarters.api.manager.*;
import org.unitedlands.quarters.object.state.QuarterType;
import org.unitedlands.quarters.object.wrapper.QuarterPermissions;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.classes.Country;
import org.unitedlands.unitedlands.classes.LocationMembership;
import org.unitedlands.unitedlands.classes.PermissionType;
import org.unitedlands.unitedlands.classes.Settlement;
import org.unitedlands.unitedlands.managers.PermissionManager;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class Quarter {

    private transient Settlement settlement;
    private List<Cuboid> cuboids;
    private final UUID creator;
    private UUID uuid = UUID.randomUUID();
    private long registered = System.currentTimeMillis();
    private UUID owner;
    private List<UUID> trusted = new ArrayList<>();
    private Double price;
    private QuarterType type = QuarterType.APARTMENT;
    private boolean isEmbassy = false;
    private String name;
    private Long claimedAt;
    private Color colour = ConfigManager.hasDefaultQuarterColour() ? ConfigManager.getDefaultQuarterColour()
            : createRandomColour();
    private final QuarterPermissions permissions = new QuarterPermissions();
    private Location anchor;
    private Float particleSize;

    public Quarter(Settlement settlement, List<Cuboid> cuboids, @Nullable UUID creator) {

        // super(createRandomName());

        this.settlement = settlement;
        this.cuboids = cuboids;
        this.creator = creator;

        Citizen citizen = getCreatorCitizen();
        if (citizen == null)
            return;

        colour = createRandomColour();
        name = createRandomName();
    }

    /**
     * This constructor is EXCLUSIVELY for internal use when porting legacy quarters
     */
    @ApiStatus.Internal
    public Quarter(Settlement settlement, List<Cuboid> cuboids, UUID uuid, long registered, UUID owner,
            List<UUID> trusted,
            Double price, QuarterType type, boolean isEmbassy, Long claimedAt, Color colour) {

        // super(createRandomName());

        this.settlement = settlement;
        this.cuboids = cuboids;
        this.creator = null;
        this.uuid = uuid;
        this.registered = registered;
        this.owner = owner;
        this.trusted = trusted;
        this.price = price;
        this.type = type;
        this.isEmbassy = isEmbassy;
        this.claimedAt = claimedAt;
        this.colour = colour;
    }

    /**
     * This method must be called to save the quarter's instance to metadata after
     * any change
     * The only exception is when using the {@link #delete()} method, that will save
     * itself
     */
    public void save() {
        QuarterManager qm = QuarterManager.getInstance();

        List<Quarter> quarters = qm.getQuarters(settlement);
        quarters.remove(this);
        quarters.add(this);

        qm.setQuarters(settlement, quarters);
    }

    /**
     * Permanently delete this quarter from the town's metadata
     */
    public void delete() {
        QuarterManager qm = QuarterManager.getInstance();

        List<Quarter> quarters = qm.getQuarters(settlement);
        quarters.remove(this);

        qm.setQuarters(settlement, quarters);
    }

    /**
     * @return An int representing the total number of blocks inside this quarter
     */
    public int getVolume() {
        int volume = 0;

        for (Cuboid cuboid : cuboids) {
            volume = volume + cuboid.getVolume();
        }

        return volume;
    }

    /**
     * @return True if the specified player is in this quarter's town
     */
    public boolean isPlayerInTown(@NotNull Player player) {
        var citizen = UnitedLandsDataManager.instance().getCitizen(player.getUniqueId());
        if (citizen == null)
            return false;
        return settlement.getCitizens().contains(citizen);
    }

    public boolean isPlayerInTown(@NotNull Citizen citizen) {
        return settlement.getCitizens().contains(citizen);
    }

    /**
     * @return True if the specified location is within this quarter's
     *         {@link org.bukkit.util.BoundingBox}
     */
    public boolean isLocationInsideBounds(@NotNull Location location) {
        for (Cuboid cuboid : cuboids) {
            if (cuboid.isLocationInsideBounds(location))
                return true;
        }

        return false;
    }

    public List<Player> getPlayersInsideBounds() {
        List<Player> players = new ArrayList<>();

        for (Cuboid cuboid : cuboids) {
            players.addAll(cuboid.getPlayersInsideBounds());
        }

        return players;
    }

    /**
     * @return True if the specified player owns this quarter or has
     *         {@link #isLandlord(Player) landlord} permissions
     */
    public boolean hasBasicCommandPermissions(@NotNull Player player) {
        if (isPlayerOwner(player))
            return true;

        return isLandlord(player);
    }

    /**
     * @return True if the specified player is in this quarter's town and is a mayor
     *         or has the landlord permission node
     */
    public boolean isLandlord(@NotNull Player player) {
        UUID uuid = player.getUniqueId();

        if (settlement.getMayor().getUuid().equals(uuid))
            return true;

        Citizen resident = UnitedLandsDataManager.instance().getCitizen(player);
        if (!settlement.equals(resident.getSettlement()))
            return false;

        return player.hasPermission("quarters.landlord");
    }

    /**
     * @return True if the quarter's price is not null
     */
    public boolean isForSale() {
        return price != null;
    }

    public @NotNull Location getFirstCornerOfFirstCuboid() {
        return cuboids.get(0).getCornerOne();
    }

    /**
     * @return The distance from the specified location, first from the
     *         {@link #anchor} if it is available, or else
     *         {@link #getFirstCornerOfFirstCuboid()}
     */
    public double getDistanceFrom(@NotNull Location location) {
        return anchor != null ? location.distance(anchor) : location.distance(getFirstCornerOfFirstCuboid());
    }

    public @Nullable Country getCountry() {
        return settlement.getCountry();
    }

    /**
     * @return True if the quarter's owner is not null
     */
    public boolean hasOwner() {
        return getOwner() != null;
    }

    /**
     * Convenience method as resident equality check has quirks
     * 
     * @return True if the specified resident owns this quarter
     */
    public boolean isResidentOwner(@NotNull Citizen citizen) {
        return isOwner(citizen.getUuid());
    }

    public boolean isPlayerOwner(@NotNull OfflinePlayer player) {
        return isOwner(player.getUniqueId());
    }

    public boolean isOwner(@NotNull UUID uuid) {
        if (owner == null)
            return false;
        return owner.equals(uuid);
    }

    /**
     * @param type     The Towny action type to check
     * @param resident The resident you would like to test permissions of
     * @return True if the resident can perform the specified action
     */
    public boolean testPermission(@NotNull PermissionType type, @NotNull Citizen citizen) {
        return getPermissions().testPermission(type, getMembership(citizen));
    }

    public int getMembership(@NotNull Citizen citizen) {
        if (isResidentOwner(citizen))
            return LocationMembership.OWNER;
        if (getTrustedResidents().contains(citizen))
            return LocationMembership.TRUSTED;
        return PermissionManager.instance().calculateSettlementRelation(settlement, citizen);
    }

    public boolean intersectsWith(BoundingBox bounding) {
        for (Cuboid cuboid : cuboids) {
            if (cuboid.intersectsWith(bounding))
                return true;
        }

        return false;
    }

    public @Nullable Cuboid getCuboidAtPlayer(@NotNull Player player) {
        for (Cuboid cuboid : cuboids) {
            if (cuboid.getPlayersInsideBounds().contains(player))
                return cuboid;
        }

        return null;
    }

    public float getParticleSizeOrResidentDefault(@NotNull Citizen citizen) {
        return getParticleSize() == null ? ResidentMetadataManager.getInstance().getParticleSize(citizen)
                : getParticleSize();
    }

    public void blinkForResident(@NotNull Citizen resident) {
        blinkForPlayer(resident.getPlayer().getPlayer());
    }

    public void blinkForPlayer(@NotNull Player player) {
        Citizen resident = UnitedLandsDataManager.instance().getCitizen(player);
        if (resident == null)
            return;

        ParticleManager.getInstance().drawParticlesAtQuarter(this, resident);
    }

    /**
     * Method used to set this quarter's price to the default if both the town has
     * sell on delete enabled, and it is not already for sale
     */
    public void setPriceToDefaultIfApplicable() {
        TownMetadataManager tmm = TownMetadataManager.getInstance();
        if (tmm.getSellOnDelete(settlement) && price == null)
            setPrice(tmm.getDefaultSellPrice(settlement));
    }

    /**
     * @return The town that this quarter is located in
     */
    public @NotNull Settlement getSettlement() {
        return settlement;
    }

    public void setSettlement(Settlement settlement) {
        this.settlement = settlement;
    }

    public void setCuboids(List<Cuboid> cuboids) {
        this.cuboids = cuboids;
    }

    /**
     * @return A list of the cuboids within this quarter
     */
    public List<Cuboid> getCuboids() {
        return this.cuboids;
    }

    public UUID getCreator() {
        return creator;
    }

    public @Nullable Citizen getCreatorCitizen() {
        if (creator == null)
            return null;
        return UnitedLandsDataManager.instance().getCitizen(creator);
    }

    /**
     * @return A unique ID for this quarter, this will not change across restarts
     */
    public @NotNull UUID getUUID() {
        return uuid;
    }

    /**
     * @return A long representing when the quarter was created
     */
    public long getRegistered() {
        return registered;
    }

    public void setOwner(UUID uuid) {
        this.owner = uuid;

        if (owner == null) {
            this.claimedAt = null;
        } else {
            this.claimedAt = System.currentTimeMillis();
        }
    }

    /**
     * @return The quarter owner's UUID
     */
    public @Nullable UUID getOwner() {
        if (owner != null && getOwnerResident() == null) {
            setOwner(null); // Owner is no longer a resident, delete them from the quarter's data
            setPriceToDefaultIfApplicable();
            save();
        }

        return owner;
    }

    /**
     * @return Gets the quarter owner as a {@link Resident}, if you want to change
     *         the owner use the {@link #setOwner(UUID)} method
     */
    public @Nullable Citizen getOwnerResident() {
        if (owner == null)
            return null;
        return UnitedLandsDataManager.instance().getCitizen(owner);
    }

    public void setTrusted(@NotNull List<UUID> trusted) {
        this.trusted = trusted;
    }

    /**
     * @return A list of trusted residents' UUIDs
     */
    public List<UUID> getTrusted() {
        if (trusted.removeIf(uuid -> UnitedLandsDataManager.instance().getCitizen(uuid) == null)) // Delete any trusted that
                                                                                             // may
            // no longer exist to prevent
            // invalid state
            save();

        return trusted;
    }

    /**
     * @return A list of all the trusted residents in this quarter
     */
    public List<Citizen> getTrustedResidents() {
        List<Citizen> trustedResidents = new ArrayList<>();

        for (UUID trustedUUID : getTrusted()) {
            trustedResidents.add(UnitedLandsDataManager.instance().getCitizen(trustedUUID));
        }

        return trustedResidents;
    }

    public void setPrice(@Nullable Double price) {
        this.price = price;
    }

    /**
     * @return The current sale price or null if it is not for sale
     */
    public @Nullable Double getPrice() {
        return price;
    }

    public void setType(@NotNull QuarterType type) {
        this.type = type;
    }

    /**
     * @return The quarter's {@link QuarterType}
     */
    public QuarterType getType() {
        return type;
    }

    /**
     * Changing this to false will remove the current owner if they are not part of
     * the quarter's town
     *
     * @param isEmbassy A boolean representing the state you want the embassy status
     *                  to be in
     */
    public void setEmbassy(boolean isEmbassy) {
        this.isEmbassy = isEmbassy;

        Citizen owner = getOwnerResident();
        if (owner != null && owner.getSettlement() != settlement)
            setOwner(null);
    }

    /**
     * Gets this quarter's embassy status
     * As opposed to how Towny handles embassies, embassy is not its own quarter
     * type, it is a separate flag
     * Being an embassy allows for certain conditions outside just ownership when
     * not in the quarter's town
     * for example, quarters of the station or common type will have their
     * functionality extended to non-residents
     *
     * @return A boolean representing whether the quarter is an embassy
     */
    public boolean isEmbassy() {
        return isEmbassy;
    }

    public void setClaimedAt(@Nullable Long claimedAt) {
        this.claimedAt = claimedAt;
    }

    /**
     * @return A Long representing when ownership of a quarter last changed
     */
    public @Nullable Long getClaimedAt() {
        return claimedAt;
    }

    public void setColour(@NotNull Color colour) {
        this.colour = colour;
    }

    public @NotNull Color getColour() {
        return colour;
    }

    public @NotNull QuarterPermissions getPermissions() {
        return permissions;
    }

    public void setAnchor(Location anchor) {
        this.anchor = anchor;
    }

    public @Nullable Location getAnchor() {
        return anchor;
    }

    public void setParticleSize(Float particleSize) {
        this.particleSize = particleSize;
    }

    public Float getParticleSize() {
        return particleSize;
    }

    // Constructor methods

    private static Color createRandomColour() {
        Random random = new Random();
        return new Color(random.nextInt(256), random.nextInt(256), random.nextInt(256));
    }

    private static String createRandomName() {
        List<String> adjectives = List.of(
                "Lovely", "Cheerful", "Upbeat", "Stylish", "Luxurious", "Elegant", "Inviting", "Welcoming",
                "Annoying", "Perturbing", "Enraging", "Dingy", "Inconvenient", "Dull", "Bland", "Gloomy");

        List<String> nouns = List.of("Quarter", "Apartment", "Flat", "Dwelling", "Residence", "Suite", "Property",
                "Tenement");

        Random random = new Random();
        String adjective = adjectives.get(random.nextInt(adjectives.size()));
        String noun = nouns.get(random.nextInt(nouns.size()));

        return adjective + " " + noun;
    }

    // Object implementation

    /**
     * @return True if the specified quarter's UUID is equal to this quarter's UUID
     */
    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Quarter quarter))
            return false;
        return uuid.equals(quarter.getUUID());
    }

    // TownyObject implementation

    public boolean exists() {
        return false;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFormattedName() {
        return getName();
    }
}
