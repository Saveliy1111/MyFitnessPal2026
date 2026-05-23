package com.fmi.myfitnesspal.command.storage.sync;

import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.storage.sync.DataSyncManager;

import java.io.IOException;
import java.util.List;

import static com.fmi.myfitnesspal.constants.GlobalConstants.NO_ARGUMENTS_REQUIRED_MESSAGE;
import static com.fmi.myfitnesspal.constants.GlobalConstants.SUCCESSFULLY_EXPORTED_DATA_MESSAGE;

public final class ExportDataCommand implements ExecutableCommand {
    private static final String COMMAND_NAME = "export-data";
    private final DataSyncManager syncManager;

    public ExportDataCommand(DataSyncManager syncManager) {
        this.syncManager = syncManager;
    }

    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        if (!arguments.isEmpty()) {
            throw new InvalidCommandException(NO_ARGUMENTS_REQUIRED_MESSAGE);
        }

        try {
            this.syncManager.exportData();
            return SUCCESSFULLY_EXPORTED_DATA_MESSAGE;
        } catch (IOException exception) {
            return "Failed to export data: " + exception.getMessage();
        }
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
