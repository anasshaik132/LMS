package com.lms.utils;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Utility class for calculating late fines
 */
public class FineCalculator {
    private static final double FINE_PER_DAY = 10.0; // Rs. 10 per day

    /**
     * Calculate fine for a late return
     * @param dueDate Due date of the book
     * @param returnDate Actual return date (or current date if not returned)
     * @return Fine amount in rupees
     */
    public static double calculateFine(LocalDate dueDate, LocalDate returnDate) {
        if (returnDate.isBefore(dueDate) || returnDate.isEqual(dueDate)) {
            return 0.0;
        }
        
        long daysLate = ChronoUnit.DAYS.between(dueDate, returnDate);
        return daysLate * FINE_PER_DAY;
    }

    /**
     * Get fine per day rate
     * @return Fine per day
     */
    public static double getFinePerDay() {
        return FINE_PER_DAY;
    }
}

