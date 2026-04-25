package com.fmi.myfitnesspal.command.user;

import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.user.observer.UserSessionListener;

import java.util.List;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.isValidUsername;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validateArgumentsCount;

public final class SwitchUserCommand implements ExecutableCommand {
    private static final int ARGUMENTS_COUNT = 1;
    private static final String COMMAND_NAME = "switch-user";
    private List<UserSessionListener> sessionListeners;

    public SwitchUserCommand(List<UserSessionListener> sessionListeners) {
        this.sessionListeners = sessionListeners;
    }

    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        validateArgumentsCount(arguments, ARGUMENTS_COUNT);

        String userName = arguments.get(0);
        if (!isValidUsername(userName)) {
            throw new InvalidCommandException("Invalid username. "
                    + "Only alphanumeric characters, dashes, and underscores are allowed (max 50 chars).");
        }

        for (UserSessionListener listener : sessionListeners) {
            listener.onUserSwitched(userName);
        }

        return "Successfully switched to user " + userName;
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
