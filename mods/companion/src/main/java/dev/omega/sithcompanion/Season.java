package dev.omega.sithcompanion;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;

/** What a chest dresses up as today. */
public final class Season {
    private static LocalDate read;
    private static String look;

    /** The look of a day, or null for an ordinary one. Christmas has the presents of the game. */
    public static String of(LocalDate day) {
        int md = day.getMonthValue() * 100 + day.getDayOfMonth();
        long easter = ChronoUnit.DAYS.between(easter(day.getYear()), day);
        if (md == 1231 || md == 101) return "new_year";
        if (md == 213 || md == 214) return "valentine";
        if (md == 317) return "patrick";
        if (md == 401) return "fools"; // before Easter, which can be on the same day
        if (easter >= -2 && easter <= 1) return "easter";
        if (md == 504) return "sith";
        if (md == 703 || md == 704) return "july";
        if (md >= 1029 && md <= 1031) return "halloween";
        if (day.equals(day.with(Month.NOVEMBER).with(TemporalAdjusters.dayOfWeekInMonth(4, DayOfWeek.THURSDAY)))) return "thanksgiving";
        return md >= 1224 || md <= 106 ? "christmas" : null; // until Epiphany
    }

    /** Every chest asks for this in every frame; the look is worked out once a day. */
    public static String today() {
        LocalDate now = LocalDate.now();
        if (!now.equals(read)) {
            look = of(now);
            read = now;
        }
        return look;
    }

    /** Easter Sunday, by the method of Meeus. */
    static LocalDate easter(int year) {
        int a = year % 19, b = year / 100, c = year % 100;
        int h = (19 * a + b - b / 4 - (b - (b + 8) / 25 + 1) / 3 + 15) % 30;
        int l = (32 + 2 * (b % 4) + 2 * (c / 4) - h - c % 4) % 7;
        int m = (a + 11 * h + 22 * l) / 451, n = h + l - 7 * m + 114;
        return LocalDate.of(year, n / 31, n % 31 + 1);
    }

    private Season() {}
}
