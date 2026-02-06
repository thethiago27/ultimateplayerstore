package net.pentazy.utils;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class PlayerStoreUtils {

    private static final Set<UUID> delete = new HashSet<>();
    private static final Set<UUID> create = new HashSet<>();
    private static final Set<UUID> update = new HashSet<>();
    private static final Set<UUID> name = new HashSet<>();
    private static final Set<UUID> updateName = new HashSet<>();
    private static final Set<UUID> broadcast = new HashSet<>();
    private static final Set<UUID> welcome = new HashSet<>();

    // Update store name
    public void addPlayerToUpdateStoreName(UUID uuid) {
        updateName.add(uuid);
    }

    public void removePlayerToUpdateStoreName(UUID uuid) {
        updateName.remove(uuid);
    }

    public boolean containsPlayerToUpdateStoreName(UUID uuid) {
        return updateName.contains(uuid);
    }

    // Welcome
    public void addPlayerToSetWelcome(UUID uuid) {
        welcome.add(uuid);
    }

    public void removePlayerToSetWelcome(UUID uuid) {
        welcome.remove(uuid);
    }

    public boolean containsPlayerToSetWelcome(UUID uuid) {
        return welcome.contains(uuid);
    }

    // Broadcast
    public void addPlayerToSendBroadcast(UUID uuid) {
        broadcast.add(uuid);
    }

    public void removePlayerToSendBroadcast(UUID uuid) {
        broadcast.remove(uuid);
    }

    public boolean containsPlayerToSendBroadcast(UUID uuid) {
        return broadcast.contains(uuid);
    }

    // Delete store
    public void addPlayerToDeleteStore(UUID uuid) {
        delete.add(uuid);
    }

    public void removePlayerToDeleteStore(UUID uuid) {
        delete.remove(uuid);
    }

    public boolean containsPlayerToDeleteStore(UUID uuid) {
        return delete.contains(uuid);
    }

    // Create store
    public void addPlayerToCreateStore(UUID uuid) {
        create.add(uuid);
    }

    public void removePlayerToCreateStore(UUID uuid) {
        create.remove(uuid);
    }

    // Update store
    public void addPlayerToUpdateStore(UUID uuid) {
        update.add(uuid);
    }

    public void removePlayerToUpdateStore(UUID uuid) {
        update.remove(uuid);
    }

    // First set name
    public void firstSetName(UUID uuid) {
        name.add(uuid);
    }

    public void removeFirstSetName(UUID uuid) {
        name.remove(uuid);
    }

    public boolean containsFirstSetName(UUID uuid) {
        return name.contains(uuid);
    }
}
