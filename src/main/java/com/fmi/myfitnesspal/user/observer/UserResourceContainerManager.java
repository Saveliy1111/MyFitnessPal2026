package com.fmi.myfitnesspal.user.observer;

import com.fmi.myfitnesspal.user.UserName;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public final class UserResourceContainerManager<T> implements UserSessionListener {
    private T activeResourceContainer;
    private Map<UserName, T> resourceContainersHolder;
    private Function<UserName, T> resourceContainerCreator;

    public UserResourceContainerManager(UserName initialUserName, Function<UserName, T> resourceContainerCreator) {
        this.resourceContainerCreator = resourceContainerCreator;
        this.resourceContainersHolder = new HashMap<>();
        onUserSwitched(initialUserName);
    }

    @Override
    public void onUserSwitched(UserName newUserName) {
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
