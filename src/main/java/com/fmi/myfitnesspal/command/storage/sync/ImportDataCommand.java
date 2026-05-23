package com.fmi.myfitnesspal.command.storage.sync;

import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.storage.sync.DataSyncManager;

import java.io.IOException;
import java.util.List;

import static com.fmi.myfitnesspal.constants.GlobalConstants.NO_ARGUMENTS_REQUIRED_MESSAGE;
import static com.fmi.myfitnesspal.constants.GlobalConstants.SUCCESSFULLY_IMPORTED_DATA_MESSAGE;

public final class ImportDataCommand implements ExecutableCommand {
    private static final String COMMAND_NAME = "import-data";
    private final DataSyncManager syncManager;

    public ImportDataCommand(DataSyncManager syncManager) {
        this.syncManager = syncManager;
    }

    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        if (!arguments.isEmpty()) {
            throw new InvalidCommandException(NO_ARGUMENTS_REQUIRED_MESSAGE);
        }

        try {
            this.syncManager.importData();
            return SUCCESSFULLY_IMPORTED_DATA_MESSAGE;
        } catch (IOException exception) {
            return "Failed to import data: " + exception.getMessage()
                    + ". WARNING: The import process failed mid-execution."
                    + " The current session state may be corrupt or incomplete.";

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
