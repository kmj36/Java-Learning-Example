package u_DateandTime.a_BasicDemo;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalUnit;

public class timeBasic {
    public static void main(String[] args) {
        System.out.println("[now()]");
        Instant now = Instant.now();
        System.out.println("Instant : " + now);

        LocalDate localDate = LocalDate.now();
        System.out.println("LocalDate : " + localDate);

        LocalTime localTime = LocalTime.now();
        System.out.println("LocalTime : " + localTime);

        LocalDateTime localDateTime = LocalDateTime.now();
        System.out.println("LocalDateTime : " + localDateTime);

        ZonedDateTime zonedDateTime = ZonedDateTime.now();
        System.out.println("ZonedDateTime : " + zonedDateTime);

        OffsetDateTime offsetDateTime = OffsetDateTime.now();
        System.out.println("OffsetDateTime : " + offsetDateTime);

        YearMonth yearMonth = YearMonth.now();
        System.out.println("YearMonth : " + yearMonth);

        MonthDay monthDay = MonthDay.now();
        System.out.println("MonthDay : " + monthDay);

        System.out.println("\n[Duration, Period]");
        Duration duration = Duration.of(90, ChronoUnit.MINUTES);
        System.out.println("Duration.ofMinutes(90, ChronoUnit.MINUTES) : " + duration);

        Period period = Period.ofDays(1825);
        System.out.println("Period.ofDays(1825) : " + period);
    }
}
