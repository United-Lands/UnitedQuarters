package org.unitedlands.quarters.api.manager;

import org.jetbrains.annotations.NotNull;
import org.unitedlands.quarters.object.base.MetadataManager;
import org.unitedlands.quarters.object.state.EntryNotificationType;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;

public final class ResidentMetadataManager extends MetadataManager<Citizen> {

    private static ResidentMetadataManager instance;

    public static final String HAS_ENTRY_NOTIFICATIONS_KEY = METADATA_PREFIX + "has_entry_notifications";
    public static final String ENTRY_NOTIFICATION_TYPE_KEY = METADATA_PREFIX + "entry_notification_type";
    public static final String HAS_ENTRY_BLINKING_KEY = METADATA_PREFIX + "has_entry_blinking";
    public static final String HAS_CONSTANT_OUTLINES_KEY = METADATA_PREFIX + "has_constant_outlines";
    public static final String HAS_RECEIVED_FREE_WAND_KEY = METADATA_PREFIX + "has_received_free_wand";
    public static final String PARTICLE_SIZE_KEY = METADATA_PREFIX + "particle_size";

    private ResidentMetadataManager() {}

    @Override
    protected void save(@NotNull Citizen citizen) {
        UnitedLandsDataManager.instance().saveCitizen(citizen);
    }

    public static ResidentMetadataManager getInstance() {
        if (instance == null) instance = new ResidentMetadataManager();
        return instance;
    }

    public void setHasEntryNotifications(@NotNull Citizen resident, boolean value) {
        setMetadataAsBoolean(resident, HAS_ENTRY_NOTIFICATIONS_KEY, value);
    }

    public boolean hasEntryNotifications(@NotNull Citizen resident) {
        return getMetadataAsBoolean(resident, HAS_ENTRY_NOTIFICATIONS_KEY, ConfigManager.getQuarterEntryNotificationsOnByDefault());
    }

    public void setEntryNotificationType(@NotNull Citizen resident, @NotNull EntryNotificationType type) {
        setMetadataAsString(resident, ENTRY_NOTIFICATION_TYPE_KEY, type.toString());
    }

    public @NotNull EntryNotificationType getEntryNotificationType(@NotNull Citizen resident) {
        EntryNotificationType def = ConfigManager.getDefaultQuarterEntryNotificationType();
        String typeString = getMetadataAsString(resident, ENTRY_NOTIFICATION_TYPE_KEY, def.toString());

        try {
            return EntryNotificationType.valueOf(typeString);
        } catch (IllegalArgumentException e) {
            return def;
        }
    }

    public void setHasEntryBlinking(@NotNull Citizen resident, boolean value) {
        setMetadataAsBoolean(resident, HAS_ENTRY_BLINKING_KEY, value);
    }

    public boolean hasEntryBlinking(@NotNull Citizen resident) {
        return getMetadataAsBoolean(resident, HAS_ENTRY_BLINKING_KEY, ConfigManager.getEntryParticleBlinkingOnByDefault());
    }

    public void setHasConstantOutlines(@NotNull Citizen resident, boolean value) {
        setMetadataAsBoolean(resident, HAS_CONSTANT_OUTLINES_KEY, value);
    }

    public boolean hasConstantOutlines(@NotNull Citizen resident) {
        return getMetadataAsBoolean(resident, HAS_CONSTANT_OUTLINES_KEY, ConfigManager.getConstantParticleOutlinesOnByDefault());
    }

    public void setHasReceivedFreeWand(@NotNull Citizen resident, boolean value) {
        setMetadataAsBoolean(resident, HAS_RECEIVED_FREE_WAND_KEY, value);
    }

    public boolean hasReceivedFreeWand(@NotNull Citizen resident) {
        return getMetadataAsBoolean(resident, HAS_RECEIVED_FREE_WAND_KEY);
    }

    public void setParticleSize(@NotNull Citizen resident, float value) {
        setMetadataAsDecimal(resident, PARTICLE_SIZE_KEY, (double) value);
    }

    public float getParticleSize(@NotNull Citizen resident) {
        return getMetadataAsDecimal(resident, PARTICLE_SIZE_KEY, (double) ConfigManager.getDefaultParticleSize()).floatValue();
    }
}
