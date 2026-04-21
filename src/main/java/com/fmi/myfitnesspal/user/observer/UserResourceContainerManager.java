package com.fmi.myfitnesspal.user.observer;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public final class UserResourceContainerManager<T> implements UserSessionListener {
    private T activeResourceContainer;
    private Map<String, T> resourceContainersHolder;
    private Function<String, T> resourceContainerCreator;

    public UserResourceContainerManager(String initialUserName, Function<String, T> resourceContainerCreator) {
        this.resourceContainerCreator = resourceContainerCreator;
        this.resourceContainersHolder = new HashMap<>();
        onUserSwitched(initialUserName);
    }

    @Override
    public void onUserSwitched(String newUserName) {
        if (!resourceContainersHolder.containsKey(newUserName)) {
            T newActiveResource = resourceContainerCreator.apply(newUserName);
            resourceContainersHolder.put(newUserName, newActiveResource);
        }

        activeResourceContainer = resourceContainersHolder.get(newUserName);
    }

    public T getActiveResourceContainer() {
        return activeResourceContainer;
    }
}
