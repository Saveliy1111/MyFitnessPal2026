package com.fmi.myfitnesspal.user.observer;

/**
 * Listener interface for receiving user session switch events.
 * Classes that need to be notified when the active user in the system changes
 * should implement this interface.
 */
public interface UserSessionListener {

    /**
     * Invoked when the active user in the system is switched.
     *
     * @param newUserName the name of the newly switched active user
     */
    void onUserSwitched(String newUserName);
}
