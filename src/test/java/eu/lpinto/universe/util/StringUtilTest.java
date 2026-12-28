package eu.lpinto.universe.util;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TimeZone;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class StringUtilTest {

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    @Test
    public void buildStringOfNoElementsIsNull() {
        assertNull(StringUtil.buildString((Object[]) null));
        assertNull(StringUtil.buildString(new Object[0]));
        assertNull(StringUtil.buildString(Collections.emptyMap()));
    }

    @Test
    public void buildStringJoinsArrayElements() {
        assertEquals("a", StringUtil.buildString(new Object[]{"a"}));
        assertEquals("a 1 b", StringUtil.buildString(new Object[]{"a", 1, "b"}));
        assertEquals("a, 1, b", StringUtil.buildString(new Object[]{"a", 1, "b"}, ", "));
    }

    @Test
    public void buildStringJoinsMapEntries() {
        Map<Object, Object> map = new LinkedHashMap<>();
        map.put("name", "Ana");
        map.put("age", 30);

        assertEquals("name : \"Ana\"; age : 30", StringUtil.buildString(map, "; "));
    }

    @Test
    public void buildStringFormatsCalendarInTheGivenTimeZone() {
        Calendar calendar = new GregorianCalendar(UTC);
        calendar.setTime(Date.from(Instant.parse("2026-03-05T23:30:00Z")));

        assertEquals("2026-03-05", StringUtil.buildString(calendar, UTC));
        assertEquals("2026-03-06", StringUtil.buildString(calendar, TimeZone.getTimeZone("GMT+02:00")));
        assertEquals("the calendar must not change", UTC, calendar.getTimeZone());
    }

    @Test
    public void buildStringKeepsTheDayOfACalendarFilledByField() {
        Calendar calendar = new GregorianCalendar(UTC);
        calendar.clear();
        calendar.set(2026, Calendar.MARCH, 5, 23, 30);

        assertEquals("2026-03-06", StringUtil.buildString(calendar, TimeZone.getTimeZone("GMT+02:00")));
    }

    @Test
    public void buildStringTimeKeepsTheTimeOfACalendarFilledByField() {
        Calendar calendar = new GregorianCalendar(UTC);
        calendar.clear();
        calendar.set(2026, Calendar.MARCH, 5, 23, 30);

        assertEquals("01:30", StringUtil.buildStringTime(calendar, TimeZone.getTimeZone("GMT+02:00")));
    }

    @Test
    public void buildStringTimeUsesTwoDigits() {
        Calendar calendar = new GregorianCalendar(UTC);
        calendar.setTime(Date.from(Instant.parse("2026-03-05T09:05:00Z")));

        assertEquals("09:05", StringUtil.buildStringTime(calendar, UTC));
    }

    @Test
    public void buildStringTimeOfADateUsesThe24HourClock() {
        assertEquals("15:05", StringUtil.buildStringTime(new GregorianCalendar(2026, Calendar.MARCH, 5, 15, 5).getTime()));
        assertEquals("00:05", StringUtil.buildStringTime(new GregorianCalendar(2026, Calendar.MARCH, 5, 0, 5).getTime()));
    }

    @Test
    public void toAsciiRemovesAccents() {
        assertEquals("Joao Acores cao", StringUtil.toAscii("Jo\u00e3o A\u00e7ores c\u00e3o"));
    }

    @Test
    public void toJsonWritesIsoDatesAndSkipsNullFields() {
        assertEquals("\"2026-03-05\"", StringUtil.toJson(LocalDate.of(2026, 3, 5)));
        assertEquals("{ }", StringUtil.toJson(new Bean()));
    }

    public static class Bean {

        public String getName() {
            return null;
        }
    }
}
