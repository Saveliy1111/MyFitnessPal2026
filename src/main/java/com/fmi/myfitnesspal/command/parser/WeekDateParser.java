package com.fmi.myfitnesspal.command.parser;

import com.fmi.myfitnesspal.exception.InvalidCommandException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.time.temporal.WeekFields;
import java.util.List;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.parseDate;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.parseInt;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validateArgumentsCount;

public final class WeekDateParser {

    private static final WeekDateParser WEEK_DATE_PARSER = new WeekDateParser();

    private WeekDateParser() {
    }

    public static WeekDateParser getInstance() {
        return WEEK_DATE_PARSER;
    }
    public LocalDate parseMonday(List<String> arguments) throws InvalidCommandException {
        validateArgumentsCount(arguments, args -> args.size() == 1 || args.size() == 2);

        String primaryInput = arguments.get(0);

        if (arguments.size() == 2) {
            int inputYear = parseInt(arguments.get(1));
            return resolveMondayDateFrom(primaryInput, inputYear);
        } else {
            return resolveMondayDateFrom(primaryInput);
        }
    }

    public int calculateWeekNumberFromDate(LocalDate date) {
        date = date.with(DayOfWeek.MONDAY);
        int weekNumber = date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);

        return weekNumber;
    }

    private LocalDate resolveMondayDateFrom(String input) throws InvalidCommandException {
        int currentYear = LocalDate.now().getYear();
        return resolveMondayDateFrom(input, currentYear);
    }

    private  LocalDate resolveMondayDateFrom(String input, int year) throws InvalidCommandException {
        try {
            int weekNumber = parseInt(input);
            return calculateMondayDateFromWeekNumber(weekNumber, year);
        } catch (InvalidCommandException e) {
            LocalDate currentWeekDay = parseDate(input);
            return currentWeekDay.with(DayOfWeek.MONDAY);
        }
    }

    private LocalDate calculateMondayDateFromWeekNumber(int weekNumber, int year)
            throws InvalidCommandException {
        if (weekNumber < 0 || weekNumber > 52) {
            throw new InvalidCommandException("Week number must be between 0 and 52");
        }

        return LocalDate.of(year, 1, 1)
                .with(WeekFields.ISO.weekOfYear(), weekNumber)
                .with(WeekFields.ISO.dayOfWeek(), 1);
    }
}
