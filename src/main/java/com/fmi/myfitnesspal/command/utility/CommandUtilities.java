package com.fmi.myfitnesspal.command.utility;

import com.fmi.myfitnesspal.constants.GlobalConstants;
import com.fmi.myfitnesspal.food.EatingTime;
import com.fmi.myfitnesspal.water.Portion;
import com.fmi.myfitnesspal.exception.InvalidCommandException;

import java.security.InvalidParameterException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.time.temporal.IsoFields;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;


public final class CommandUtilities {
    private CommandUtilities() {
    }

    public static final String DATE_TODAY = "today";
    public static final String DATE_FORMAT = "dd.MM.yyyy";
    public static final String TIME_NOW = "now";
    public static final String TIME_FORMAT = "HH:mm";
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DATE_FORMAT);
    public static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern(TIME_FORMAT);


    public static void validateArgumentsCount(List<String> arguments, int expectedCount)
            throws InvalidCommandException {
        if (arguments.size() != expectedCount) {
            throw new InvalidCommandException("Command expected to be with " + expectedCount + " arguments");
        }
    }

    public static void validateArgumentsCount(List<String> arguments, Predicate<List<String>> validator)
            throws InvalidCommandException {
        if (!validator.test(arguments)) {
            throw new InvalidCommandException(GlobalConstants.NOT_VALID_ARGUMENTS_COUNT_MESSAGE);
        }
    }

    public static void validatePositiveValues(int... arguments)
        throws InvalidCommandException {
        for (int number : arguments) {
            if (number < 0) {
                throw new InvalidCommandException(GlobalConstants.NOT_VALID_ARGUMENTS_NEGATIVE_VALUE_MESSAGE);
            }
        }
    }

    public static LocalDate parseDate(String date) throws InvalidCommandException {
        if (date.equalsIgnoreCase(DATE_TODAY)) {
            return LocalDate.now();
        }

        try {
            return LocalDate.parse(date, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new InvalidCommandException("Date must be passed in " + DATE_FORMAT + " format", e);
        }
    }

    public static LocalTime parseTime(String time) throws InvalidCommandException {
        if (time.equalsIgnoreCase(TIME_NOW)) {
            return LocalTime.now();
        }

        try {
            return LocalTime.parse(time, TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new InvalidCommandException("Time must be passed in " + TIME_FORMAT + " format", e);
        }
    }

    public static int parseInt(String number) throws InvalidCommandException {
        try {
            return Integer.parseInt(number);
        } catch (NumberFormatException e) {
            throw new InvalidCommandException("The number provided is not valid integer", e);
        }
    }

    public static double parseDouble(String number) throws InvalidCommandException {
        try {
            return Double.parseDouble(number);
        } catch (NumberFormatException e) {
            throw new InvalidCommandException(GlobalConstants.NOT_VALID_DOUBLE_MESSAGE, e);
        }
    }

    public static Optional<Double> parseDoubleOptional(String number) throws InvalidCommandException {
        if (number.equals(GlobalConstants.EMPTY_OPTIONAL_VALUE)) {
            return Optional.empty();
        }

        double value = parseDouble(number);
        return Optional.of(value);
    }

    public static Portion parsePortion(String portion) throws InvalidCommandException {
        try {
            return Portion.valueOf(portion);
        } catch (IllegalArgumentException e) {
            throw new InvalidCommandException("The water portion does not exist", e);
        }
    }

    public static EatingTime parseEatingTime(String eatingTime) throws InvalidCommandException {
        try {
            return EatingTime.valueOf(eatingTime.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidCommandException(GlobalConstants.NOT_EXISTING_EATING_TIME_MESSAGE, e);
        }
    }

    public static LocalDate resolveMondayDateFrom(String input) throws InvalidCommandException {
        try {
            int weekNumber = parseInt(input);
            int currentYear = LocalDate.now().getYear();

            return calculateMondayDateFromWeekNumber(weekNumber, currentYear);

        } catch (InvalidCommandException e) {
            LocalDate currentWeekDay = parseDate(input);
            return currentWeekDay.with(DayOfWeek.MONDAY);
        }
    }

    public static int calculateWeekNumberFromDate(LocalDate date) {
        date = date.with(DayOfWeek.MONDAY);
        int weekNumber = date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);

        return weekNumber;
    }

    public static LocalDate calculateMondayDateFromWeekNumber(int weekNumber, int year)
            throws InvalidParameterException {
        if (weekNumber < 0 || weekNumber > 52) {
            throw new InvalidParameterException("Week number must be between 0 and 52");
        }

        return LocalDate.of(year, 1, 1)
                .with(WeekFields.ISO.weekOfYear(), weekNumber)
                .with(WeekFields.ISO.dayOfWeek(), 1);
    }

    public static String formatTimeDuration(int totalMinutes) {
        if (totalMinutes >= 60) {
            int hours = totalMinutes / 60;
            int minutes = totalMinutes % 60;
            return String.format("%dh %dmin", hours, minutes);
        }
        return String.format("%d min", totalMinutes);
    }

    public static String getShortNameOfDayOfWeek(LocalDate inputDate) {
        return inputDate.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
    }
}
