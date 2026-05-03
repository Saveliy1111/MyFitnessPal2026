package com.fmi.myfitnesspal.command.user;

import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.user.CurrentSessionUser;
import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.UserName;
import com.fmi.myfitnesspal.user.observer.UserSessionListener;
import com.fmi.myfitnesspal.user.userpool.UserPool;

import java.util.List;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.isValidUsername;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validateArgumentsCount;
import static com.fmi.myfitnesspal.constants.GlobalConstants.INVALID_USERNAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.NOT_EXISTING_USER_MESSAGE;

public final class SwitchUserCommand implements ExecutableCommand {
    private static final int ARGUMENTS_COUNT = 1;
    private static final String COMMAND_NAME = "switch-user";

    private UserPool userPool;
    private List<UserSessionListener> sessionListeners;
    private final CurrentSessionUser sessionUser;

    public SwitchUserCommand(UserPool userPool,
                             List<UserSessionListener> sessionListeners,
                             CurrentSessionUser sessionUser) {
        this.userPool = userPool;
        this.sessionListeners = sessionListeners;
        this.sessionUser = sessionUser;
    }

    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        validateArgumentsCount(arguments, ARGUMENTS_COUNT);

        UserName userName = extractUserName(arguments.get(0));
        if (!userPool.contains(userName)) {
            throw new InvalidCommandException(NOT_EXISTING_USER_MESSAGE);
        }

        User user = userPool.getUser(userName);
        this.sessionUser.setUser(user);

        for (UserSessionListener listener : sessionListeners) {
            listener.onUserSwitched(userName);
        }

        return "Successfully switched to user " + userName.userName();
    }

    private UserName extractUserName(String rawUsername) throws InvalidCommandException {
        if (!isValidUsername(rawUsername)) {
            throw new InvalidCommandException(INVALID_USERNAME);
        }
        return new UserName(rawUsername);
    }

    @Override
    public String name() {
        return COMMAND_NAME;
    }

    @Override
    public String getHelp() {
        return COMMAND_NAME + " <userName>";
    }
}
