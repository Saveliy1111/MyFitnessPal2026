package com.fmi.myfitnesspal.command.user;

import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.user.CurrentSessionUser;
import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.UserName;
import com.fmi.myfitnesspal.user.observer.UserSessionListener;
import com.fmi.myfitnesspal.user.userpool.UserPool;

import java.util.List;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validateArgumentsCount;
import static com.fmi.myfitnesspal.constants.GlobalConstants.NOT_EXISTING_USER_MESSAGE;
import static com.fmi.myfitnesspal.constants.GlobalConstants.NOT_MATCHING_PASSWORD_MESSAGE;

public final class SwitchUserCommand implements ExecutableCommand {
    private static final int ARGUMENTS_COUNT = 2;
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

        UserName userName = extractRawUserName(arguments.get(0));
        String rawPassword = extractRawPassword(arguments.get(1));

        if (!userPool.contains(userName)) {
            throw new InvalidCommandException(NOT_EXISTING_USER_MESSAGE);
        }

        User user = userPool.getUser(userName);

        if (!user.getPassword().isMatching(rawPassword)) {
            throw new InvalidCommandException(NOT_MATCHING_PASSWORD_MESSAGE);
        }

        this.sessionUser.setUser(user);

        for (UserSessionListener listener : sessionListeners) {
            listener.onUserSwitched(userName);
        }

        return "Successfully switched to user " + userName.userName();
    }

    private UserName extractRawUserName(String rawUsername) throws InvalidCommandException {
        try {
            return new UserName(rawUsername);
        } catch (IllegalArgumentException e) {
            throw new InvalidCommandException(e.getMessage());
        }
    }

    private String extractRawPassword(String rawPassword) throws InvalidCommandException {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new InvalidCommandException("Password argument cannot be null or empty.");
        }
        return rawPassword;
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
