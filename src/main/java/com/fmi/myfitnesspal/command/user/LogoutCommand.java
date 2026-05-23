package com.fmi.myfitnesspal.command.user;

import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.user.UserSessionManager;

import java.util.List;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validateArgumentsCount;
import static com.fmi.myfitnesspal.constants.GlobalConstants.SUCCESSFULLY_LOGGED_OUT_MESSAGE;

public final class LogoutCommand implements ExecutableCommand {

    private static final int ARGUMENTS_COUNT = 0;
    private static final String COMMAND_NAME = "logout";

    private final UserSessionManager sessionUser;

    public LogoutCommand(UserSessionManager sessionUser) {
        this.sessionUser = sessionUser;
    }

    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        validateArgumentsCount(arguments, ARGUMENTS_COUNT);

        if (sessionUser.getCurrentUser() == null) {
            throw new InvalidCommandException("You are already in Guest mode.");
        }

        this.sessionUser.logout();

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
