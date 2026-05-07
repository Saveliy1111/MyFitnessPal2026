package org.external.storage.dataholder.water;

import com.fmi.myfitnesspal.water.WaterIntakeEntry;

import java.time.LocalDate;

public record WaterJsonFormat(
        String date,
        int ml
) {
    public WaterIntakeEntry toDomain() {
        return new WaterIntakeEntry(
                LocalDate.parse(this.date),
                this.ml
        );
    }

    public static WaterJsonFormat toJson(WaterIntakeEntry entry) {
        return new WaterJsonFormat(
                entry.date().toString(),
                entry.quantityInMl()
        );
    }

}
