package com.fmi.myfitnesspal.storage.sync;

import com.fmi.myfitnesspal.storage.DataStorage;

import static com.fmi.myfitnesspal.utility.validator.Validator.requireNotNull;

/**
 * A generic context container that encapsulates an active data resource
 * and its corresponding persistence storage mechanism.
 * This record is designed to group logically coupled resource-storage pairs together.
 *
 * @param <T>      the type of the managed resource
 * @param resource the active component holding the session data; must not be null
 * @param storage  the data storage handler responsible for loading and saving the resource; must not be null
 * @param cleaner the method describing how a specific resource can be cleaned
 */
public record SyncContext<T>(T resource, DataStorage<T> storage, Runnable cleaner) {


    public SyncContext {
        requireNotNull(resource, "Resource cannot be null");
        requireNotNull(storage, "Storage cannot be null");
        requireNotNull(cleaner, "Cleaner cannot be null");
    }

    /**
     * Executes the encapsulated clearing logic for this specific context.
     */
    public void clearResource() {
        cleaner.run();
    }
}
