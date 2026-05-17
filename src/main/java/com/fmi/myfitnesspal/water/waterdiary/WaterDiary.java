package com.fmi.myfitnesspal.water.waterdiary;

import com.fmi.myfitnesspal.exception.WaterNotLoggedException;
import com.fmi.myfitnesspal.water.Portion;
import com.fmi.myfitnesspal.water.WaterIntakeEntry;

import java.time.LocalDate;
import java.util.List;

/**
 * Defines the contract for a daily water intake diary.
 */
public interface WaterDiary {

    /**
     * Adds water intake for a specific date.
     *
     * @param date the date for which water intake is being recorded
     * @param portion the portion of water to be added (represented by Portion)
     */
    void addWater(LocalDate date, Portion portion);

    /**
     * Adds a specified quantity of water for a given date.
     *
     * @param date the date for which water quantity is being recorded
     * @param quantity the quantity of water (in milliliters) to be added
     */
    void addWater(LocalDate date, int quantity);

    /**
     * Removes a specified quantity of water for a given date.
     *
     * @param date the date for which water quantity is being removed
     * @param quantity the quantity of water (in milliliters) to be removed
     * @throws WaterNotLoggedException if no water intake is recorded for the given date
     */
    void removeWater(LocalDate date, int quantity) throws WaterNotLoggedException;

    /**
     * Removes a portion of water for a given date.
     *
     * @param date the date for which water portion is being removed
     * @param portion the portion of water to be removed (represented by Portion)
     * @throws WaterNotLoggedException if no water intake is recorded for the given date
     */
    void removeWater(LocalDate date, Portion portion) throws WaterNotLoggedException;

    /**
     * Retrieves the total amount of water recorded for a specific date.
     *
     * @param date the date for which water intake is being queried
     * @return the total amount of water (in milliliters) recorded for the given date,
     *         or 0 if no water intake is recorded for that date
     */
    int getDailyWater(LocalDate date);

    /**
     * Retrieves all water intake records.
     *
     * @return a list containing all current water diary entries
     */
    List<WaterIntakeEntry> getAllRecords();


    /**
     * Clears all water intake entries from the diary
     */
    void clear();
}
