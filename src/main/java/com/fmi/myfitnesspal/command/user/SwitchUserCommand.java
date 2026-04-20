package com.fmi.myfitnesspal.command.user;

import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.water.waterdiary.UserWaterDiary;
import com.fmi.myfitnesspal.water.waterdiary.WaterDiary;

import java.util.List;

public class SwitchUserCommand implements ExecutableCommand {
    private int ARGUMENTS_COUNT = 1;
    private static final String COMMAND_NAME = "switch-user";
    private UserWaterDiary userWaterDiary;

    public SwitchUserCommand(UserWaterDiary userWaterDiary) {
        this.userWaterDiary = userWaterDiary;
    }

    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        String userName = arguments.get(0);
        userWaterDiary.switchCurrentUser(userName);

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
