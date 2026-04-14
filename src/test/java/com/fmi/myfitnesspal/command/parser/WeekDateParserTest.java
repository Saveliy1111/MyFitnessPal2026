package com.fmi.myfitnesspal.command.parser;

import com.fmi.myfitnesspal.exception.InvalidCommandException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.security.InvalidParameterException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public final class WeekDateParserTest {

    private WeekDateParser weekDateParser;

    @BeforeEach
    void setUp() {
        weekDateParser = new WeekDateParser();
    }

    @Test
    void testParseMondayWithValidDate() throws InvalidCommandException {
        LocalDate mondayDate = weekDateParser.parseMonday(List.of("14.12.2022"));
        LocalDate expectedDateOfMonday = LocalDate.of(2022, 12, 12);

        assertEquals(expectedDateOfMonday, mondayDate,
                "Monday date should match expected date from the given week");
    }

    @Test
    void testParseMondayWithValidWeekNumberOnly() throws InvalidCommandException {
        LocalDate mondayDate = weekDateParser.parseMonday(List.of("15"));

        int currentYear = LocalDate.now().getYear();
        LocalDate expectedDate = LocalDate.of(currentYear, 1, 1)
                .with(WeekFields.ISO.weekOfYear(), 15)
                .with(WeekFields.ISO.dayOfWeek(), 1);

        assertEquals(expectedDate, mondayDate, "Should use current year when only weekNumber is given");
    }

    @Test
    void testParseMondayWithValidWeekNumberAndYear() throws InvalidCommandException {
        LocalDate mondayDate = weekDateParser.parseMonday(List.of("15", "2023"));
        LocalDate expectedDateOfMonday = LocalDate.of(2023, 4, 10);

        assertEquals(DayOfWeek.MONDAY, mondayDate.getDayOfWeek(), "Day of week should be Monday");
        assertEquals(2023, mondayDate.getYear(), "Year should be 2023");
        assertEquals(expectedDateOfMonday, mondayDate, "Dates should match exactly");
    }

    @Test
    void testParseMondayThrowsExceptionWithInvalidInputString() {
        assertThrows(InvalidCommandException.class,
                () -> weekDateParser.parseMonday(List.of("invalid-input")),
                "Should throw InvalidCommandException when input is neither a week number nor a date format");
    }

    @Test
    void testParseMondayThrowsExceptionWithInvalidYearString() {
        assertThrows(InvalidCommandException.class,
                () -> weekDateParser.parseMonday(List.of("15", "not-a-year")),
                "Should throw InvalidCommandException when the second argument (year) is not an integer");
    }

    @Test
    void testParseMondayThrowsExceptionWithNegativeWeekNumber() {
        assertThrows(InvalidParameterException.class,
                () -> weekDateParser.parseMonday(List.of("-1", "2023")),
                "Should throw InvalidParameterException when week is negative");
    }

    @Test
    void testParseMondayThrowsExceptionWithWeekNumberAbove52() {
        assertThrows(InvalidParameterException.class,
                () -> weekDateParser.parseMonday(List.of("53", "2023")),
                "Should throw InvalidParameterException when week is above 52");
    }

    @Test
    void testParseMondayThrowsExceptionWhenArgumentsCountIsZero() {
        assertThrows(InvalidCommandException.class,
                () -> weekDateParser.parseMonday(List.of()),
                "Should throw InvalidCommandException when arguments list is empty");
    }

    @Test
    void testParseMondayThrowsExceptionWhenArgumentsCountIsGreaterThanTwo() {
        assertThrows(InvalidCommandException.class,
                () -> weekDateParser.parseMonday(List.of("15", "2023", "extra-arg")),
                "Should throw InvalidCommandException when more than 2 arguments are provided");
    }

    @Test
    void testCalculateWeekNumberFromDateWithValidDate() {
        LocalDate testDate = LocalDate.of(2023, 4, 10);

        int weekNumberOfDate = weekDateParser.calculateWeekNumberFromDate(testDate);
        assertEquals(15, weekNumberOfDate,
                "Week number should match expected value");
    }
}
