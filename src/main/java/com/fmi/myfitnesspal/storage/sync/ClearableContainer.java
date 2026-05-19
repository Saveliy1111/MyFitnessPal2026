package com.fmi.myfitnesspal.storage.sync;

/**
 * Represents a resource that can be cleared or reset to an empty state.
 * This interface is primarily utilized by synchronization managers (such as {@link FileSyncManager})
 * to safely wipe the in-memory state of a resource before loading new data from an external source.
 */
public interface ClearableContainer {

    /**
     * Clears the underlying data of the resource, completely resetting it
     * to its initial, empty state.
     */
    void clear();
}
