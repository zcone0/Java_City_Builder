package domainpackage.model.engine;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class GameClockTest {
    @Test
    public void twentyRealSecondsAdvanceOneWeekdayAtNormalSpeed() {
        GameClock clock = new GameClock();
        clock.setPaused(false);

        clock.advance(20);

        assertEquals("Tuesday 12:00 AM", clock.getDisplayTime());
    }

    @Test
    public void halfAndDoubleSpeedAdjustDayLength() {
        GameClock clock = new GameClock();
        clock.setPaused(false);
        clock.setSpeed(0.5);
        clock.advance(40);
        assertEquals("Tuesday 12:00 AM", clock.getDisplayTime());

        clock.setSpeed(2.0);
        clock.advance(10);
        assertEquals("Wednesday 12:00 AM", clock.getDisplayTime());
    }

    @Test
    public void pausedClockDoesNotAdvance() {
        GameClock clock = new GameClock();

        clock.advance(60);

        assertEquals("Monday 12:00 AM", clock.getDisplayTime());
    }

    @Test
    public void weekdayCyclesAfterSevenDays() {
        GameClock clock = new GameClock();
        clock.setPaused(false);

        clock.advance(7 * 60);

        assertEquals("Monday 12:00 AM", clock.getDisplayTime());
    }

    @Test
    public void formatsMidnightNoonAnd24HourTime() {
        assertEquals("Monday 12:00 AM", new GameClock(0).getDisplayTime());
        assertEquals("Monday 12:00 PM", new GameClock(12 * 60).getDisplayTime());
        assertEquals("Monday 00:00", new GameClock(0).getDisplayTime(true));
        assertEquals("Monday 12:00", new GameClock(12 * 60).getDisplayTime(true));
        assertEquals("Monday 23:55", new GameClock(24 * 60 - 1).getDisplayTime(true));
    }

    @Test
    public void displayedTimeAdvancesInFiveMinuteStepsWithoutChangingSimulationTime() {
        GameClock clock = new GameClock(4);

        assertEquals("Monday 12:00 AM", clock.getDisplayTime());
        assertEquals(4, clock.getElapsedGameMinutes());
        assertEquals("Monday 12:05 AM", new GameClock(5).getDisplayTime());
        assertEquals("Monday 00:05", new GameClock(9).getDisplayTime(true));
    }
}