package com.fmi.myfitnesspal.storage.strategy;

import java.util.List;

/**
 * Defines the contract for mapping between the application's domain containers
 * and their corresponding JSON data models.
 * This strategy isolates the data translation logic from the file I/O operations.
 *
 * @param <T>         the type of the domain container (e.g., InMemoryFoodPool, InMemoryWaterDiary)
 * @param <JsonModel> the type of the JSON data model (e.g., FoodJsonFormat, WaterJsonFormat)
 */
public interface StorageMappingStrategy<T, JsonModel> {

    /**
     * Extracts data from the given domain container and converts it into a list
     * of JSON models ready for serialization.
     *
     * @param container the domain container holding the business data
     * @return a list of JSON models representing the container's contents
     */
    List<JsonModel> extractJsonData(T container);

    /**
     * Populates the given domain container using the provided list of deserialized
     * JSON models.
     *
     * @param container the domain container to be populated
     * @param data      the list of JSON models read from the external storage
     */
    void fillDomain(T container, List<JsonModel> data);
}
