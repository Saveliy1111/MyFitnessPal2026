package com.fmi.myfitnesspal.storage;

import java.io.IOException;
import java.nio.file.Path;


/**
 * A generic interface representing a data storage port in the application's architecture.
 * It defines the contract for persisting and retrieving data of a specific type,
 * abstracting away the underlying storage mechanism (e.g., file system, database, external API).
 *
 * @param <T> the type of the domain model or collection to be stored or loaded (e.g., FoodPool, WaterDiary)
 */
public interface DataStorage<T> {

    void save(T data, Path filePath) throws IOException;

    void load(T data, Path filePath) throws IOException;
}
