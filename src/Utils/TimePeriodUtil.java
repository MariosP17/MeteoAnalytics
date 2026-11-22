package Utils;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TimePeriodUtil {

    public record TimePeriod(String startDate, String endDate) {}

    public static boolean isValidTimePeriod(String startDateString, String endDateString){
        LocalDate startDate = LocalDate.parse(startDateString);
        LocalDate endDate = LocalDate.parse(endDateString);
        if (startDate.isAfter(LocalDate.now()) || endDate.isAfter(LocalDate.now())) return false;
        return !endDate.isBefore(startDate);
    }
}
