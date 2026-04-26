package org.external.storage.dataholder.user;

import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.userpool.UserPool;

import java.util.ArrayList;
import java.util.List;

public record UserPoolJsonFormat(
        List<UserJsonFormat> users
) {
    public static UserPoolJsonFormat toJson(UserPool userPool) {
        List<UserJsonFormat> jsonCreatedUsers = new ArrayList<>();

        for (User user : userPool.getAllUsers()) {
            jsonCreatedUsers.add(UserJsonFormat.toJson(user));
        }

        return new UserPoolJsonFormat(jsonCreatedUsers);
    }

    public List<User> toDomain() {
        List<User> domainCreatedUsers = new ArrayList<>();

        if (this.users != null) {
            for (UserJsonFormat jsonUser : this.users) {
                domainCreatedUsers.add(jsonUser.toDomain());
            }
        }

        return domainCreatedUsers;
    }
}
