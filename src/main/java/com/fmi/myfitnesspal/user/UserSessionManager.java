package com.fmi.myfitnesspal.user;

import com.fmi.myfitnesspal.user.observer.UserSessionListener;

import java.util.List;

import static com.fmi.myfitnesspal.constants.GlobalConstants.GUEST_USERNAME;

public final class UserSessionManager {
    private final List<UserSessionListener> sessionListeners;
    private User currentUser;

    public UserSessionManager(List<UserSessionListener> listeners) {
        this.sessionListeners = listeners;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void login(User user) {
        this.currentUser = user;
        notifyListeners(user.getUserName());
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    public void logout() {
        this.currentUser = null;
        notifyListeners(new UserName(GUEST_USERNAME));
    }

    private void notifyListeners(UserName userName) {
        for (UserSessionListener listener : sessionListeners) {
            listener.onUserSwitched(userName);
        }
    }
}
