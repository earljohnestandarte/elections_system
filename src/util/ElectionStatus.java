package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ElectionStatus {

    public static String getStatus(String startDateStr, String endDateStr) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        LocalDate currentDate = LocalDate.now();
        LocalDate startDate = LocalDate.parse(startDateStr, formatter);
        LocalDate endDate = LocalDate.parse(endDateStr, formatter);

        if (currentDate.isBefore(startDate)) {
            return "Coming";
        } else if (!currentDate.isBefore(startDate) && !currentDate.isAfter(endDate)) {
            // currentDate >= startDate && currentDate <= endDate
            return "Active";
        } else if (currentDate.isAfter(endDate)) {
            return "Ended";
        }

        return "Unknown"; // fallback, just in case
    }

}

