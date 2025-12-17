import java.util.Calendar;

public class getCurrentDate {
    public static String getDate() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        String newDate = String.format("%04d-%02d-%02d", year, month, day);
        return newDate;
    }
}