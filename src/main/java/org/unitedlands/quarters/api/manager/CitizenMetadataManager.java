package org.unitedlands.quarters.api.manager;

import org.jetbrains.annotations.NotNull;
import org.unitedlands.quarters.object.base.MetadataManager;
import org.unitedlands.quarters.object.state.EntryNotificationType;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;

public final class CitizenMetadataManager extends MetadataManager<Citizen> {

    private static CitizenMetadataManager instance;

    public static final String HAS_ENTRY_NOTIFICATIONS_KEY = METADATA_PREFIX + "has_entry_notifications";
    public static final String ENTRY_NOTIFICATION_TYPE_KEY = METADATA_PREFIX + "entry_notification_type";
    public static final String HAS_ENTRY_BLINKING_KEY = METADATA_PREFIX + "has_entry_blinking";
    public static final String HAS_CONSTANT_OUTLINES_KEY = METADATA_PREFIX + "has_constant_outlines";
    public static final String HAS_RECEIVED_FREE_WAND_KEY = METADATA_PREFIX + "has_received_free_wand";
    public static final String PARTICLE_SIZE_KEY = METADATA_PREFIX + "particle_size";

    private CitizenMetadataManager() {}

    @Override
    protected void save(@NotNull Citizen citizen) {
        UnitedLandsDataManager.instance().saveCitizen(citizen);
    }

    public static CitizenMetadataManager getInstance() {
        if (instance == null) instance = new CitizenMetadataManager();
        return instance;
    }

    public void setHasEntryNotifications(@NotNull Citizen citizen, boolean value) {
        setMetadataAsBoolean(citizen, HAS_ENTRY_NOTIFICATIONS_KEY, value);
    }

    public boolean hasEntryNotifications(@NotNull Citizen citizen) {
        return getMetadataAsBoolean(citizen, HAS_ENTRY_NOTIFICATIONS_KEY, ConfigManager.getQuarterEntryNotificationsOnByDefault());
    }

    public void setEntryNotificationType(@NotNull Citizen citizen, @NotNull EntryNotificationType type) {
        setMetadataAsString(citizen, ENTRY_NOTIFICATION_TYPE_KEY, type.toString());
    }

    public @NotNull EntryNotificationType getEntryNotificationType(@NotNull Citizen citizen) {
        EntryNotificationType def = ConfigManager.getDefaultQuarterEntryNotificationType();
        String typeString = getMetadataAsString(citizen, ENTRY_NOTIFICATION_TYPE_KEY, def.toString());

        try {
            return EntryNotificationType.valueOf(typeString);
        } catch (IllegalArgumentException e) {
            return def;
        }
    }

    public void setHasEntryBlinking(@NotNull Citizen citizen, boolean value) {
        setMetadataAsBoolean(citizen, HAS_ENTRY_BLINKING_KEY, value);
    }

    public boolean hasEntryBlinking(@NotNull Citizen citizen) {
        return getMetadataAsBoolean(citizen, HAS_ENTRY_BLINKING_KEY, ConfigManager.getEntryParticleBlinkingOnByDefault());
    }

    public void setHasConstantOutlines(@NotNull Citizen citizen, boolean value) {
        setMetadataAsBoolean(citizen, HAS_CONSTANT_OUTLINES_KEY, value);
    }

    public boolean hasConstantOutlines(@NotNull Citizen citizen) {
        return getMetadataAsBoolean(citizen, HAS_CONSTANT_OUTLINES_KEY, ConfigManager.getConstantParticleOutlinesOnByDefault());
    }

    public void setHasReceivedFreeWand(@NotNull Citizen citizen, boolean value) {
        setMetadataAsBoolean(citizen, HAS_RECEIVED_FREE_WAND_KEY, value);
    }

    public boolean hasReceivedFreeWand(@NotNull Citizen citizen) {
        return getMetadataAsBoolean(citizen, HAS_RECEIVED_FREE_WAND_KEY);
    }

    public void setParticleSize(@NotNull Citizen citizen, float value) {
        setMetadataAsDecimal(citizen, PARTICLE_SIZE_KEY, (double) value);
    }

    public float getParticleSize(@NotNull Citizen citizen) {
        return getMetadataAsDecimal(citizen, PARTICLE_SIZE_KEY, (double) ConfigManager.getDefaultParticleSize()).floatValue();
    }
}
