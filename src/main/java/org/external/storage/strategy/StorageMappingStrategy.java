package org.external.storage.strategy;


/**
 * Defines the contract for mapping between the application's domain containers
 * and their corresponding JSON data models.
 * This strategy isolates the data translation logic from the file I/O operations.
 *
 * @param <T>         the type of the domain container (e.g., InMemoryFoodPool, InMemoryWaterDiary)
 * @param <JsonModel> the type of the complete JSON data payload (e.g., FoodPoolJsonFormat, WaterDiaryJsonFormat)
 */
public interface StorageMappingStrategy<T, JsonModel> {

    /**
     * Extracts data from the given domain container and converts it into a list
     * of JSON models ready for serialization.
     *
     * @param container the domain container holding the business data
     * @return a single JSON model representing the container's complete contents
     */
    JsonModel extractJsonData(T container);

    /**
     * Populates the given domain container using the provided list of deserialized
     * JSON models.
     *
     * @param container the domain container to be populated
     * @param data      the complete JSON model read from the external storage
     */
    void fillDomain(T container, JsonModel data);
}
