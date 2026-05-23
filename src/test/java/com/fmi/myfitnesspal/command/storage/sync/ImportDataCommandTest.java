package com.fmi.myfitnesspal.command.storage.sync;

import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.storage.sync.DataSyncManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.List;

import static com.fmi.myfitnesspal.constants.GlobalConstants.NO_ARGUMENTS_REQUIRED_MESSAGE;
import static com.fmi.myfitnesspal.constants.GlobalConstants.SUCCESSFULLY_IMPORTED_DATA_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class ImportDataCommandTest {

    @Mock
    private DataSyncManager syncManagerMock;

    @InjectMocks
    private ImportDataCommand importDataCommand;

    @Test
    void testExecuteSuccessfullyImportsData() throws Exception {
        String resultMessage = importDataCommand.execute(List.of());

        assertEquals(SUCCESSFULLY_IMPORTED_DATA_MESSAGE, resultMessage);
        verify(syncManagerMock, times(1)).importData();
    }

    @Test
    void testExecuteThrowsExceptionWhenArgumentsAreProvided() {
        InvalidCommandException exception = assertThrows(InvalidCommandException.class,
                () -> importDataCommand.execute(List.of("extra_arg")));

        assertEquals(NO_ARGUMENTS_REQUIRED_MESSAGE, exception.getMessage());
        verifyNoInteractions(syncManagerMock);
    }

    @Test
    void testExecuteReturnsErrorMessageWhenIOExceptionIsThrown() throws Exception {
        String errorMessage = "File reading error";
        doThrow(new IOException(errorMessage)).when(syncManagerMock).importData();

        String resultMessage = importDataCommand.execute(List.of());
        String expectedMessage = "Failed to import data: " + errorMessage
                + ". WARNING: The import process failed mid-execution."
                + " The current session state may be corrupt or incomplete.";

        assertEquals(expectedMessage, resultMessage);
        verify(syncManagerMock, times(1)).importData();
    }

    @Test
    void testNameReturnsCorrectValue() {
        assertEquals("import-data", importDataCommand.name());
    }

    @Test
    void testGetHelpReturnsCorrectValue() {
        assertEquals("Usage: import-data", importDataCommand.getHelp());
    }
}
