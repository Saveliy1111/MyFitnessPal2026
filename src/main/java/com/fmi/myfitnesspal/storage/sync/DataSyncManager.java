package com.fmi.myfitnesspal.storage.sync;

import java.io.IOException;

public interface DataSyncManager {
    void exportData() throws IOException;
    void importData() throws IOException;
}
