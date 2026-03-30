package org.external.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fmi.myfitnesspal.storage.DataStorage;
import com.fmi.myfitnesspal.storage.strategy.StorageMappingStrategy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Universal Jackson-based implementation of the {@link DataStorage} interface.
 * It uses a {@link StorageMappingStrategy} to delegate the translation between
 * domain objects and JSON models, adhering to the Strategy Design Pattern.
 */
public final class JacksonFileStorage<T, JsonModel> implements DataStorage<T> {

    private final ObjectMapper mapper;
    private final Class<JsonModel> jsonModelClass;
    private final StorageMappingStrategy<T, JsonModel> storageMappingStrategy;

    public JacksonFileStorage(Class<JsonModel> jsonModelClass,
                              StorageMappingStrategy<T, JsonModel> storageMappingStrategy) {

        this.jsonModelClass = jsonModelClass;
        this.storageMappingStrategy = storageMappingStrategy;
        this.mapper = new ObjectMapper();
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public void save(T container, Path filePath) throws IOException {
        List<JsonModel> jsonData = storageMappingStrategy.extractJsonData(container);
        String jsonDataString = mapper.writeValueAsString(jsonData);
        Files.writeString(filePath, jsonDataString);
    }

    @Override
    public void load(T container, Path filePath) throws IOException {
        if (isInvalidFile(filePath)) {
            return;
        }

        String jsonDataString = Files.readString(filePath);
        if (jsonDataString.isBlank()) {
            return;
        }

        List<JsonModel> jsonData = deserializeJson(jsonDataString);
        storageMappingStrategy.fillDomain(container, jsonData);
    }

    private boolean isInvalidFile(Path filePath) {
        return !Files.exists(filePath);
    }

    private List<JsonModel> deserializeJson(String jsonData) throws IOException {
        CollectionType listType = mapper.getTypeFactory()
                .constructCollectionType(List.class, jsonModelClass);

        return mapper.readValue(jsonData, listType);
    }
}
