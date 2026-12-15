package cz.techtools.tv.streamer;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class TimeFormatTest {
    @Test
    public void formatsMinutesAndHours() {
        assertEquals("0:00", TimeFormat.format(0));
        assertEquals("0:09", TimeFormat.format(9.99));
        assertEquals("4:05", TimeFormat.format(245));
        assertEquals("59:59", TimeFormat.format(3599));
        assertEquals("1:00:00", TimeFormat.format(3600));
        assertEquals("1:02:03", TimeFormat.format(3723.4));
    }

    @Test
    public void unknownLengthAndNegativeTimes() {
        assertEquals("--:--", TimeFormat.format(Double.NaN));
        assertEquals("--:--", TimeFormat.format(Double.POSITIVE_INFINITY));
        assertEquals("0:00", TimeFormat.format(-3));
    }

    @Test
    public void progressOutOfAThousand() {
        assertEquals(0, TimeFormat.permille(0, 100));
        assertEquals(500, TimeFormat.permille(50, 100));
        assertEquals(1000, TimeFormat.permille(100, 100));
        assertEquals(1000, TimeFormat.permille(120, 100));
        assertEquals(0, TimeFormat.permille(10, Double.NaN));
        assertEquals(0, TimeFormat.permille(10, 0));
        assertEquals(0, TimeFormat.permille(10, Double.POSITIVE_INFINITY));
    }
}
