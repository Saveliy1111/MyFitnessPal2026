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
import static com.fmi.myfitnesspal.constants.GlobalConstants.SUCCESSFULLY_EXPORTED_DATA_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class ExportDataCommandTest {

    @Mock
    private DataSyncManager syncManagerMock;

    @InjectMocks
    private ExportDataCommand exportDataCommand;

    @Test
    void testExecuteSuccessfullyExportsData() throws Exception {
        String resultMessage = exportDataCommand.execute(List.of());

        assertEquals(SUCCESSFULLY_EXPORTED_DATA_MESSAGE, resultMessage);
        verify(syncManagerMock, times(1)).exportData();
    }

    @Test
    void testExecuteThrowsExceptionWhenArgumentsAreProvided() {
        InvalidCommandException exception = assertThrows(InvalidCommandException.class,
                () -> exportDataCommand.execute(List.of("unexpected_arg")));

        assertEquals(NO_ARGUMENTS_REQUIRED_MESSAGE, exception.getMessage());
        verifyNoInteractions(syncManagerMock);
    }

    @Test
    void testExecuteReturnsErrorMessageWhenIOExceptionIsThrown() throws Exception {
        String errorMessage = "Permission denied";
        doThrow(new IOException(errorMessage)).when(syncManagerMock).exportData();

        String resultMessage = exportDataCommand.execute(List.of());

        assertEquals("Failed to export data: " + errorMessage, resultMessage);
        verify(syncManagerMock, times(1)).exportData();
    }

    @Test
    void testNameReturnsCorrectValue() {
        assertEquals("export-data", exportDataCommand.name());
    }

    @Test
    void testGetHelpReturnsCorrectValue() {
        assertEquals("Usage: export-data", exportDataCommand.getHelp());
    }
}
