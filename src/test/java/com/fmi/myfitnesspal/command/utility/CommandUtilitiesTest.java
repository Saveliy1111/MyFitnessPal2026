package com.fmi.myfitnesspal.command.utility;

import com.fmi.myfitnesspal.exception.InvalidCommandException;
import org.junit.jupiter.api.Test;

import java.security.InvalidParameterException;
import java.time.DayOfWeek;
import java.time.LocalDate;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.calculateMondayDateFromWeekNumber;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.calculateWeekNumberFromDate;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.resolveMondayDateFrom;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CommandUtilitiesTest {

    @Test
    void testFormatTimeDurationUnderOneHour() {
        assertEquals("0 min", CommandUtilities.formatTimeDuration(0));
        assertEquals("45 min", CommandUtilities.formatTimeDuration(45));
        assertEquals("59 min", CommandUtilities.formatTimeDuration(59));
    }

    @Test
    void testFormatTimeDurationOverOneHour() {
        assertEquals("1h 0min", CommandUtilities.formatTimeDuration(60));
        assertEquals("1h 30min", CommandUtilities.formatTimeDuration(90));
        assertEquals("2h 5min", CommandUtilities.formatTimeDuration(125));
    }

    @Test
    void testResolveMondayDateFromValidDate() throws InvalidCommandException {
        LocalDate mondayDate = resolveMondayDateFrom("14.12.2022");
        LocalDate expectedDateOfMonday = LocalDate.of(2022, 12, 12);
        assertEquals(expectedDateOfMonday, mondayDate, "Monday date should match expected date");
    }

    @Test
    void testResolveMondayDateFromValidWeekNumber() throws InvalidCommandException {
        LocalDate mondayDate = CommandUtilities.resolveMondayDateFrom("15");

        // We use .now() here, because if the input of the resolveMondayDateFrom method is week number,
        // then the result is always from the CURRENT YEAR
        int currentYear = LocalDate.now().getYear();
        LocalDate expectedDate = calculateMondayDateFromWeekNumber(15, currentYear);

        assertEquals(expectedDate, mondayDate, "Should use current year when weekNumber is given");
    }

    @Test
    void testResolveMondayDateFromThrowsExceptionWithInvalidInput() {
        assertThrows(InvalidCommandException.class,
                () -> CommandUtilities.resolveMondayDateFrom("invalid-input"),
                "Should throw InvalidCommandException when input is invalid");
    }

    @Test
    void testCalculateWeekNumberFromDate() {
        LocalDate date = LocalDate.of(2023, 4, 10);

        int weekNumberOfDate = calculateWeekNumberFromDate(date);
        assertEquals(15, weekNumberOfDate,
                "Week number should match expected value");
    }

    @Test
    void calculateMondayDateFromWeekNumberWithValidArguments() throws InvalidParameterException {
        LocalDate mondayDate = calculateMondayDateFromWeekNumber(15, 2023);

        LocalDate expectedDateOfMonday = LocalDate.of(2023, 4, 10);

        assertEquals(DayOfWeek.MONDAY, mondayDate.getDayOfWeek(), "Day of week should be Monday");
        assertEquals(2023, mondayDate.getYear(), "Year should be 2023");
        assertEquals(expectedDateOfMonday, mondayDate,  "Dates should match");
    }

    @Test
    void testCalculateMondayDateFromWeekNumberWithInvalidWeekNumber() throws InvalidParameterException {
        assertThrows(InvalidParameterException.class,
                () -> CommandUtilities.calculateMondayDateFromWeekNumber(-1, 2023),
                "Should throw InvalidParameterException when week is negative");

        assertThrows(InvalidParameterException.class,
                () -> CommandUtilities.calculateMondayDateFromWeekNumber(53, 2023),
                "Should throw InvalidParameterException when week is above 52");
    }


}
