package com.fmi.myfitnesspal.user;

public final class CurrentSessionUser {

    private User user;

    public CurrentSessionUser() {
        this.user = null;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
