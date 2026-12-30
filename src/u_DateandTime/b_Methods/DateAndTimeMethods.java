package u_DateandTime.b_Methods;

import java.time.*;
public class DateAndTimeMethods {
    static void main(String[] args) {
        Instant instant = Instant.now();

        LocalDate date = LocalDate.of(1999, 12, 31);
        LocalTime time = LocalTime.parse("21:54");
        LocalDateTime dateTime = LocalDateTime.from(ZonedDateTime.now());
        ZonedDateTime zonedDateTime = ZonedDateTime.of(2999, 12, 31, 23, 59,59, 999999999, ZoneId.of("Asia/Seoul"));
        OffsetDateTime offsetDateTime = OffsetDateTime.of(3999, 12, 31, 23, 59,59, 999999999, ZoneOffset.of("Z"));
        YearMonth yearMonth = YearMonth.of(4999, 12);
        MonthDay monthDay = MonthDay.of(12, 31);
        
        System.out.println(date);
        System.out.println(time);
        System.out.println(dateTime);
        System.out.println(zonedDateTime.getDayOfWeek());
        if(zonedDateTime.isAfter(dateTime.atZone(ZoneId.of("Asia/Seoul"))))
            System.out.println(dateTime + " < " + zonedDateTime);
        System.out.println(offsetDateTime.withYear(2026));
        System.out.println(yearMonth.minusYears(2973));
        System.out.println(monthDay.atYear(2026).atTime(23, 59, 59).atZone(ZoneId.of("Asia/Seoul")).toInstant());
    }
}
