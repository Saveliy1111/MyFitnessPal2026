package com.fmi.myfitnesspal.water;

import java.time.LocalDate;

public record WaterIntakeEntry(LocalDate date, int quantityInMl) {
}
