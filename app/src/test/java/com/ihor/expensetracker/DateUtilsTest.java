package com.ihor.expensetracker;

import static org.junit.Assert.assertEquals;

import com.ihor.expensetracker.util.DateUtils;

import org.junit.Test;

import java.util.Calendar;

public class DateUtilsTest {

    private Calendar at(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        return c;
    }

    @Test
    public void endOfMonth_leapFebruary_isThe29th() {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(2028, Calendar.FEBRUARY, 10, 15, 30);

        Calendar end = at(DateUtils.endOfMonth(c.getTimeInMillis()));
        assertEquals(29, end.get(Calendar.DAY_OF_MONTH));
        assertEquals(23, end.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void startOfMonth_isFirstDayAtMidnight() {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(2026, Calendar.NOVEMBER, 18, 9, 45);

        Calendar start = at(DateUtils.startOfMonth(c.getTimeInMillis()));
        assertEquals(1, start.get(Calendar.DAY_OF_MONTH));
        assertEquals(0, start.get(Calendar.HOUR_OF_DAY));
    }
}
