package com.fmi.myfitnesspal.user.observer;

import com.fmi.myfitnesspal.user.UserName;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public final class UserBoundResource<T> implements UserSessionListener {
    private T activeResource;
    private Map<UserName, T> resourceCache;
    private Function<UserName, T> resourceCreator;

    public UserBoundResource(UserName initialUserName, Function<UserName, T> resourceCreator) {
        this.resourceCreator = resourceCreator;
        this.resourceCache = new HashMap<>();
        onUserSwitched(initialUserName);
    }

    @Override
    public void onUserSwitched(UserName newUserName) {
        if (!resourceCache.containsKey(newUserName)) {
            T newActiveResource = resourceCreator.apply(newUserName);
            resourceCache.put(newUserName, newActiveResource);
        }

        activeResource = resourceCache.get(newUserName);
    }

    public T getActiveResource() {
        return activeResource;
    }
}
