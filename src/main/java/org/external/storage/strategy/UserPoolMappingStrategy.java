package org.external.storage.strategy;

import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.userpool.UserPool;
import org.external.storage.dataholder.user.UserPoolJsonFormat;

public final class UserPoolMappingStrategy implements StorageMappingStrategy<UserPool, UserPoolJsonFormat> {

    @Override
    public UserPoolJsonFormat extractJsonData(UserPool userPool) {
        return UserPoolJsonFormat.toJson(userPool);
    }

    @Override
    public void fillDomain(UserPool userPool, UserPoolJsonFormat jsonUserPoolData) {
        if (jsonUserPoolData == null) {
            return;
        }

        for (User user : jsonUserPoolData.toDomain()) {
            userPool.addUser(user);
        }
    }
}
