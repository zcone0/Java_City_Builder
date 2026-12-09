package domainpackage.model.engine;

public class GameClock {
    private static final String[] DAYS_OF_WEEK = {
            "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    };
    private static final long MINUTES_PER_DAY = 24 * 60;
    private static final double REAL_SECONDS_PER_GAME_DAY = 20.0;

    private long elapsedGameMinutes;
    private double fractionalGameMinutes;
    private double speed = 1.0;
    private boolean paused = true;

    public GameClock() {
        this(0);
    }

    public GameClock(long elapsedGameMinutes) {
        this.elapsedGameMinutes = Math.max(0, elapsedGameMinutes);
    }

    public void advance(double elapsedRealSeconds) {
        if (paused || !Double.isFinite(elapsedRealSeconds) || elapsedRealSeconds <= 0) {
            return;
        }

        fractionalGameMinutes += elapsedRealSeconds * speed * MINUTES_PER_DAY
                / REAL_SECONDS_PER_GAME_DAY;
        long minutesToAdvance = (long) fractionalGameMinutes;
        elapsedGameMinutes += minutesToAdvance;
        fractionalGameMinutes -= minutesToAdvance;
    }

    public void setSpeed(double speed) {
        if (speed != 0.5 && speed != 1.0 && speed != 2.0) {
            throw new IllegalArgumentException("Speed must be 0.5, 1, or 2.");
        }
        this.speed = speed;
    }

    public double getSpeed() {
        return speed;
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
    }

    public boolean isPaused() {
        return paused;
    }

    public long getElapsedGameMinutes() {
        return elapsedGameMinutes;
    }

    public String getDisplayTime() {
        return getDisplayTime(false);
    }

    public String getDisplayTime(boolean use24HourTime) {
        long dayNumber = elapsedGameMinutes / MINUTES_PER_DAY;
        int minuteOfDay = (int) (elapsedGameMinutes % MINUTES_PER_DAY);
        minuteOfDay -= minuteOfDay % 5;
        int hour = minuteOfDay / 60;
        int minute = minuteOfDay % 60;
        String dayName = DAYS_OF_WEEK[(int) (dayNumber % DAYS_OF_WEEK.length)];
        if (use24HourTime) {
            return String.format("%s %02d:%02d", dayName, hour, minute);
        }

        String period = hour < 12 ? "AM" : "PM";
        int displayHour = hour % 12;
        if (displayHour == 0) {
            displayHour = 12;
        }
        return String.format("%s %02d:%02d %s", dayName, displayHour, minute, period);
    }
}