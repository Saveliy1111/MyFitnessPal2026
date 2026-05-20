package com.fmi.myfitnesspal.command.user;

import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.user.CurrentSessionUser;
import com.fmi.myfitnesspal.user.UserName;
import com.fmi.myfitnesspal.user.observer.UserSessionListener;

import java.util.List;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validateArgumentsCount;
import static com.fmi.myfitnesspal.constants.GlobalConstants.GUEST_USERNAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.SUCCESSFULLY_LOGGED_OUT_MESSAGE;

public final class LogoutCommand implements ExecutableCommand {

    private static final int ARGUMENTS_COUNT = 0;
    private static final String COMMAND_NAME = "logout";

    private final CurrentSessionUser sessionUser;
    private final List<UserSessionListener> sessionListeners;

    public LogoutCommand(CurrentSessionUser sessionUser, List<UserSessionListener> sessionListeners) {
        this.sessionUser = sessionUser;
        this.sessionListeners = sessionListeners;
    }

    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        validateArgumentsCount(arguments, ARGUMENTS_COUNT);

        if (sessionUser.getUser() == null) {
            throw new InvalidCommandException("You are already in Guest mode.");
        }

        this.sessionUser.setUser(null);

        UserName guestNotificationName = new UserName(GUEST_USERNAME);
        for (UserSessionListener listener : sessionListeners) {
            listener.onUserSwitched(guestNotificationName);
        }

        return SUCCESSFULLY_LOGGED_OUT_MESSAGE;
    }

    @Override
    public String name() {
        return COMMAND_NAME;
    }

    @Override
    public String getHelp() {
        return "Usage: " + COMMAND_NAME;
    }
}
