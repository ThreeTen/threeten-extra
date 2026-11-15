/*
 * Copyright (c) 2007-present, Stephen Colebourne & Michael Nascimento Santos
 *
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 *  * Redistributions of source code must retain the above copyright notice,
 *    this list of conditions and the following disclaimer.
 *
 *  * Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 *  * Neither the name of JSR-310 nor the names of its contributors
 *    may be used to endorse or promote products derived from this software
 *    without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
 * LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
 * A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR
 * CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL,
 * EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO,
 * PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR
 * PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF
 * LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING
 * NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package org.threeten.extra.chrono;

import static java.time.temporal.ChronoField.ALIGNED_DAY_OF_WEEK_IN_MONTH;
import static java.time.temporal.ChronoField.ALIGNED_DAY_OF_WEEK_IN_YEAR;
import static java.time.temporal.ChronoField.ALIGNED_WEEK_OF_MONTH;
import static java.time.temporal.ChronoField.ALIGNED_WEEK_OF_YEAR;
import static java.time.temporal.ChronoField.DAY_OF_MONTH;
import static java.time.temporal.ChronoField.DAY_OF_WEEK;
import static java.time.temporal.ChronoField.DAY_OF_YEAR;
import static java.time.temporal.ChronoField.EPOCH_DAY;
import static java.time.temporal.ChronoField.ERA;
import static java.time.temporal.ChronoField.MINUTE_OF_DAY;
import static java.time.temporal.ChronoField.MONTH_OF_YEAR;
import static java.time.temporal.ChronoField.PROLEPTIC_MONTH;
import static java.time.temporal.ChronoField.YEAR;
import static java.time.temporal.ChronoField.YEAR_OF_ERA;
import static java.time.temporal.ChronoUnit.CENTURIES;
import static java.time.temporal.ChronoUnit.DAYS;
import static java.time.temporal.ChronoUnit.DECADES;
import static java.time.temporal.ChronoUnit.ERAS;
import static java.time.temporal.ChronoUnit.MILLENNIA;
import static java.time.temporal.ChronoUnit.MINUTES;
import static java.time.temporal.ChronoUnit.MONTHS;
import static java.time.temporal.ChronoUnit.WEEKS;
import static java.time.temporal.ChronoUnit.YEARS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.common.testing.EqualsTester;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.Period;
import java.time.chrono.ChronoPeriod;
import java.time.chrono.Chronology;
import java.time.chrono.Era;
import java.time.chrono.IsoEra;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoField;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalUnit;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.time.temporal.ValueRange;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntPredicate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Test.
 */
public class TestDiscordianChronology {

    private static final DiscordianChronology CHRONOLOGY = DiscordianChronology.INSTANCE;

    //-----------------------------------------------------------------------
    // Chronology.of(String)
    //-----------------------------------------------------------------------
    @Test
    public void test_chronology_of_name() {
        Chronology chrono = Chronology.of("Discordian");
        assertNotNull(chrono);
        assertEquals(DiscordianChronology.INSTANCE, chrono);
        assertEquals("Discordian", chrono.getId());
        assertEquals("discordian", chrono.getCalendarType());
    }

    @Test
    public void test_chronology_of_name_id() {
        Chronology chrono = Chronology.of("discordian");
        assertNotNull(chrono);
        assertEquals(DiscordianChronology.INSTANCE, chrono);
        assertEquals("Discordian", chrono.getId());
        assertEquals("discordian", chrono.getCalendarType());
    }

    //-----------------------------------------------------------------------
    // creation, toLocalDate()
    //-----------------------------------------------------------------------
    public static Object[][] data_samples() {
        return new Object[][] {
            {DiscordianDate.of(2, 1, 1), LocalDate.of(-1164, 1, 1)},
            {DiscordianDate.of(166, 1, 1), LocalDate.of(-1000, 1, 1)},
            {DiscordianDate.of(1156, 1, 1), LocalDate.of(-10, 1, 1)},
            {DiscordianDate.of(1166, 1, 1), LocalDate.of(0, 1, 1)},

            {DiscordianDate.of(1167, 1, 1), LocalDate.of(1, 1, 1)},
            {DiscordianDate.of(1167, 1, 2), LocalDate.of(1, 1, 2)},
            {DiscordianDate.of(1167, 1, 3), LocalDate.of(1, 1, 3)},

            {DiscordianDate.of(1167, 1, 57), LocalDate.of(1, 2, 26)},
            {DiscordianDate.of(1167, 1, 58), LocalDate.of(1, 2, 27)},
            {DiscordianDate.of(1167, 1, 59), LocalDate.of(1, 2, 28)},
            {DiscordianDate.of(1167, 1, 60), LocalDate.of(1, 3, 1)},

            {DiscordianDate.of(1170, 1, 57), LocalDate.of(4, 2, 26)},
            {DiscordianDate.of(1170, 1, 58), LocalDate.of(4, 2, 27)},
            {DiscordianDate.of(1170, 1, 59), LocalDate.of(4, 2, 28)},
            {DiscordianDate.of(1170, 0, 0), LocalDate.of(4, 2, 29)},
            {DiscordianDate.of(1170, 1, 60), LocalDate.of(4, 3, 1)},

            {DiscordianDate.of(1266, 1, 57), LocalDate.of(100, 2, 26)},
            {DiscordianDate.of(1266, 1, 58), LocalDate.of(100, 2, 27)},
            {DiscordianDate.of(1266, 1, 59), LocalDate.of(100, 2, 28)},
            {DiscordianDate.of(1266, 1, 60), LocalDate.of(100, 3, 1)},
            {DiscordianDate.of(1266, 1, 61), LocalDate.of(100, 3, 2)},

            {DiscordianDate.of(1166, 5, 73), LocalDate.of(0, 12, 31)},
            {DiscordianDate.of(1166, 5, 72), LocalDate.of(0, 12, 30)},

            {DiscordianDate.of(2748, 4, 68), LocalDate.of(1582, 10, 14)},
            {DiscordianDate.of(2748, 4, 69), LocalDate.of(1582, 10, 15)},
            {DiscordianDate.of(3111, 5, 24), LocalDate.of(1945, 11, 12)},

            {DiscordianDate.of(3178, 3, 40), LocalDate.of(2012, 7, 5)},
            {DiscordianDate.of(3178, 3, 41), LocalDate.of(2012, 7, 6)},
        };
    }

    @ParameterizedTest
    @MethodSource("data_samples")
    public void test_LocalDate_from_DiscordianDate(DiscordianDate discordian, LocalDate iso) {
        assertEquals(iso, LocalDate.from(discordian));
    }

    @ParameterizedTest
    @MethodSource("data_samples")
    public void test_DiscordianDate_from_LocalDate(DiscordianDate discordian, LocalDate iso) {
        assertEquals(discordian, DiscordianDate.from(iso));
    }

    @ParameterizedTest
    @MethodSource("data_samples")
    public void test_DiscordianDate_chronology_dateEpochDay(DiscordianDate discordian, LocalDate iso) {
        assertEquals(discordian, DiscordianChronology.INSTANCE.dateEpochDay(iso.toEpochDay()));
    }

    @ParameterizedTest
    @MethodSource("data_samples")
    public void test_DiscordianDate_toEpochDay(DiscordianDate discordian, LocalDate iso) {
        assertEquals(iso.toEpochDay(), discordian.toEpochDay());
    }

    @ParameterizedTest
    @MethodSource("data_samples")
    public void test_DiscordianDate_until_DiscordianDate(DiscordianDate discordian, LocalDate iso) {
        assertEquals(CHRONOLOGY.period(0,  0, 0), discordian.until(discordian));
    }

    @ParameterizedTest
    @MethodSource("data_samples")
    public void test_DiscordianDate_until_LocalDate(DiscordianDate discordian, LocalDate iso) {
        assertEquals(CHRONOLOGY.period(0, 0, 0), discordian.until(iso));
    }

    @ParameterizedTest
    @MethodSource("data_samples")
    public void test_LocalDate_until_DiscordianDate(DiscordianDate discordian, LocalDate iso) {
        assertEquals(Period.ZERO, iso.until(discordian));
    }

    @ParameterizedTest
    @MethodSource("data_samples")
    public void test_Chronology_date_Temporal(DiscordianDate discordian, LocalDate iso) {
        assertEquals(discordian, DiscordianChronology.INSTANCE.date(iso));
    }

    @ParameterizedTest
    @MethodSource("data_samples")
    public void test_plusDays(DiscordianDate discordian, LocalDate iso) {
        assertEquals(iso, LocalDate.from(discordian.plus(0, DAYS)));
        assertEquals(iso.plusDays(1), LocalDate.from(discordian.plus(1, DAYS)));
        assertEquals(iso.plusDays(35), LocalDate.from(discordian.plus(35, DAYS)));
        assertEquals(iso.plusDays(-1), LocalDate.from(discordian.plus(-1, DAYS)));
        assertEquals(iso.plusDays(-60), LocalDate.from(discordian.plus(-60, DAYS)));
    }

    @ParameterizedTest
    @MethodSource("data_samples")
    public void test_minusDays(DiscordianDate discordian, LocalDate iso) {
        assertEquals(iso, LocalDate.from(discordian.minus(0, DAYS)));
        assertEquals(iso.minusDays(1), LocalDate.from(discordian.minus(1, DAYS)));
        assertEquals(iso.minusDays(35), LocalDate.from(discordian.minus(35, DAYS)));
        assertEquals(iso.minusDays(-1), LocalDate.from(discordian.minus(-1, DAYS)));
        assertEquals(iso.minusDays(-60), LocalDate.from(discordian.minus(-60, DAYS)));
    }

    @ParameterizedTest
    @MethodSource("data_samples")
    public void test_until_DAYS(DiscordianDate discordian, LocalDate iso) {
        assertEquals(0, discordian.until(iso.plusDays(0), DAYS));
        assertEquals(1, discordian.until(iso.plusDays(1), DAYS));
        assertEquals(35, discordian.until(iso.plusDays(35), DAYS));
        assertEquals(-40, discordian.until(iso.minusDays(40), DAYS));
    }

    @Test
    public void test_weekCalculations_ignoresStTibs() {
        // when starting from a regular date, weeks ignore St.Tibs, and thus it can never be the result
        for (int i = 1; i <= 5; i++) {
            LocalDate iso = LocalDate.of(2016, 1, i);
            DiscordianDate discordian = DiscordianDate.from(iso);
            for (int j = 1; j <= 70; j++) {
                LocalDate isoEnd = iso.plusDays(j * 5);
                DiscordianDate discordianEnd = discordian.plus(j, WEEKS);
                if (isoEnd.getMonthValue() >= 3 || (isoEnd.getMonthValue() == 2 && isoEnd.getDayOfMonth() == 29)) {
                    isoEnd = isoEnd.plusDays(1);
                }
                assertEquals(isoEnd.toEpochDay(), discordianEnd.toEpochDay());
                assertEquals(j, discordian.until(discordianEnd, WEEKS));
                // minus
                assertEquals(iso.toEpochDay(), discordianEnd.minus(j, WEEKS).toEpochDay());
                assertEquals(-j, discordianEnd.until(discordian, WEEKS));
                assertEquals(discordianEnd, discordian.plus(discordian.until(discordianEnd)));
            }
        }
    }

    @Test
    public void test_monthCalculations_ignoresStTibs() {
        // when starting from a regular date, months ignore St.Tibs, and thus it can never be the result
        for (int i = 1; i <= 73; i++) {
            LocalDate iso = LocalDate.ofYearDay(2016, i);
            if (iso.getMonthValue() == 2 && iso.getDayOfMonth() == 29) {
                continue;  // skip St Tibs
            }
            DiscordianDate discordian = DiscordianDate.from(iso);
            for (int j = 1; j <= 3; j++) {
                LocalDate isoEnd = iso.plusDays(j * 73);
                DiscordianDate discordianEnd = discordian.plus(j, MONTHS);
                if (iso.getMonthValue() <= 2 &&
                        (isoEnd.getMonthValue() >= 3 || (isoEnd.getMonthValue() == 2 && isoEnd.getDayOfMonth() == 29))) {
                    isoEnd = isoEnd.plusDays(1);
                }
                assertEquals(isoEnd.toEpochDay(), discordianEnd.toEpochDay());
                assertEquals(j, discordian.until(discordianEnd, MONTHS));
                // minus
                assertEquals(iso.toEpochDay(), discordianEnd.minus(j, MONTHS).toEpochDay());
                assertEquals(-j, discordianEnd.until(discordian, MONTHS));
                // until
                assertEquals(CHRONOLOGY.period(0, j, 0), discordian.until(discordianEnd));
                assertEquals(CHRONOLOGY.period(0, -j, 0), discordianEnd.until(discordian));
            }
        }
    }

    @Test
    public void test_yearCalculations_ignoresStTibs() {
        // when starting from a regular date, years ignore St.Tibs, and thus it can never be the result
        for (int i = 1; i <= 360; i++) {
            if (i == 60) {
                continue;  // skip St Tibs
            }
            LocalDate iso = LocalDate.ofYearDay(2016, i);
            DiscordianDate discordian = DiscordianDate.from(iso);
            LocalDate isoEnd = iso.plusYears(1);
            DiscordianDate discordianEnd = discordian.plus(1, YEARS);
            assertEquals(isoEnd.toEpochDay(), discordianEnd.toEpochDay());
            assertEquals(1, discordian.until(discordianEnd, YEARS));
            // minus
            assertEquals(iso.toEpochDay(), discordianEnd.minus(1, YEARS).toEpochDay());
            assertEquals(-1, discordianEnd.until(discordian, YEARS));
            // until
            assertEquals(CHRONOLOGY.period(1, 0, 0), discordian.until(discordianEnd));
            assertEquals(CHRONOLOGY.period(-1, 0, 0), discordianEnd.until(discordian));
        }
    }

    @Test
    public void test_weekCalculations_fromStTibs() {
        // St.Tib's Day is preserved when adding a whole number of weeks that lands on week 12 of a leap year.
        // otherwise the previous valid date (day-of-week 4) is used
        DiscordianDate discordianStTibs = DiscordianDate.of(3182, 0, 0);  // ISO year 2016 (leap)
        for (int i = -3; i <= 3; i++) {
            DiscordianDate discordianEnd = discordianStTibs.plus(i, WEEKS);
            assertEquals(discordianStTibs.plus(i * 5L + (i < 0 ? -1 : 0), DAYS), discordianEnd);
            assertEquals(discordianStTibs.plus(-i, WEEKS), discordianStTibs.minus(i, WEEKS));
            if (i >= 0) {
                // St.Tibs behaves as the 59th/day-of-week 4, so a full unit is only complete one step later
                assertEquals(Math.max(i - 1, 0), discordianStTibs.until(discordianEnd, WEEKS));
                assertEquals(discordianEnd, discordianStTibs.plus(discordianStTibs.until(discordianEnd)));
            }
        }
        assertEquals(DiscordianDate.of(3186, 0, 0), discordianStTibs.plus(73 * 4, WEEKS));
        assertEquals(DiscordianDate.of(3190, 0, 0), discordianStTibs.plus(73 * 8, WEEKS));
        assertEquals(DiscordianDate.of(3178, 0, 0), discordianStTibs.plus(-73 * 4, WEEKS));
    }

    @Test
    public void test_monthCalculations_fromStTibs() {
        // St.Tib's Day is preserved when adding a whole number of months that lands on month 1 of a leap year.
        // otherwise the previous valid date (day 59) is used
        DiscordianDate discordianStTibs = DiscordianDate.of(3182, 0, 0);  // ISO year 2016 (leap)
        for (int i = -3; i <= 3; i++) {
            DiscordianDate discordianEnd = discordianStTibs.plus(i, MONTHS);
            assertEquals(discordianStTibs.plus(i * 73L + (i < 0 ? -1 : 0), DAYS), discordianEnd);
            assertEquals(discordianStTibs.plus(-i, MONTHS), discordianStTibs.minus(i, MONTHS));
            if (i >= 0) {
                assertEquals(Math.max(i - 1, 0), discordianStTibs.until(discordianEnd, MONTHS));
                assertEquals(discordianEnd, discordianStTibs.plus(discordianStTibs.until(discordianEnd)));
            }
        }
        assertEquals(DiscordianDate.of(3186, 0, 0), discordianStTibs.plus(5 * 4, MONTHS));
        assertEquals(DiscordianDate.of(3190, 0, 0), discordianStTibs.plus(5 * 8, MONTHS));
        assertEquals(DiscordianDate.of(3178, 0, 0), discordianStTibs.plus(-5 * 4, MONTHS));
    }

    @Test
    public void test_yearCalculations_fromStTibs() {
        // St.Tib's Day is preserved when adding years that land on another leap year.
        // otherwise the previous valid date (month 1, day 59) is used
        DiscordianDate discordianStTibs = DiscordianDate.of(3182, 0, 0);  // ISO year 2016 (leap)
        for (int i = -3; i <= 3; i++) {
            DiscordianDate discordianEnd = discordianStTibs.plus(i, YEARS);
            assertEquals(discordianStTibs.plus(i * 365L + (i < 0 ? -1 : 0), DAYS), discordianEnd);
            assertEquals(discordianStTibs.plus(-i, YEARS), discordianStTibs.minus(i, YEARS));
            if (i >= 0) {
                assertEquals(Math.max(i - 1, 0), discordianStTibs.until(discordianEnd, YEARS));
                assertEquals(discordianEnd, discordianStTibs.plus(discordianStTibs.until(discordianEnd)));
            }
        }
        assertEquals(DiscordianDate.of(3186, 0, 0), discordianStTibs.plus(4, YEARS));
        assertEquals(DiscordianDate.of(3190, 0, 0), discordianStTibs.plus(8, YEARS));
        assertEquals(DiscordianDate.of(3178, 0, 0), discordianStTibs.plus(-4, YEARS));
    }

    @Test
    public void test_unitCalculations_fromStTibs_acrossCentury() {
        DiscordianDate stTibs2096 = DiscordianDate.of(3262, 0, 0);
        DiscordianDate february28_2100 = DiscordianDate.of(3266, 1, 59);

        assertEquals(february28_2100, stTibs2096.plus(73 * 4, WEEKS));
        assertEquals(february28_2100, stTibs2096.plus(20, MONTHS));
        assertEquals(february28_2100, stTibs2096.plus(4, YEARS));

        DiscordianDate stTibs2104 = DiscordianDate.of(3270, 0, 0);
        assertEquals(february28_2100, stTibs2104.plus(-73 * 4, WEEKS));
    }

    public static Object[][] data_badDates() {
        return new Object[][] {
            {1900, 0, 0},

            {1900, -1, 1},
            {1900, 0, 1},
            {1900, 6, 1},
            {1900, 7, 1},

            {1900, 1, -1},
            {1900, 1, 0},
            {1900, 1, 74},

            {1900, 0, 0},

            {1900, 5, -1},
            {1900, 5, 0},
            {1900, 5, 74},

            {1900, 2, 74},
            {1900, 3, 74},
            {1900, 4, 74},
        };
    }

    @ParameterizedTest
    @MethodSource("data_badDates")
    public void test_badDates(int year, int month, int dom) {
        assertThrows(DateTimeException.class, () -> DiscordianDate.of(year, month, dom));
    }

    @Test
    public void test_chronology_dateYearDay_badDate() {
        assertThrows(DateTimeException.class, () -> DiscordianChronology.INSTANCE.dateYearDay(2001, 366));
    }

    //-----------------------------------------------------------------------
    // isLeapYear()
    //-----------------------------------------------------------------------
    @Test
    public void test_isLeapYear_loop() {
        IntPredicate isLeapYear = year -> {
            int offsetYear = year - 1166;
            return offsetYear % 4 == 0 && (offsetYear % 400 == 0 || offsetYear % 100 != 0);
        };
        for (int year = 1066; year < 1567; year++) {
            DiscordianDate base = DiscordianDate.of(year, 1, 1);
            assertEquals(isLeapYear.test(year), base.isLeapYear());
            assertEquals(isLeapYear.test(year), DiscordianChronology.INSTANCE.isLeapYear(year));
        }
    }

    @Test
    public void test_isLeapYear_specific() {
        assertTrue(DiscordianChronology.INSTANCE.isLeapYear(1174));
        assertFalse(DiscordianChronology.INSTANCE.isLeapYear(1173));
        assertFalse(DiscordianChronology.INSTANCE.isLeapYear(1172));
        assertFalse(DiscordianChronology.INSTANCE.isLeapYear(1171));
        assertTrue(DiscordianChronology.INSTANCE.isLeapYear(1170));
        assertFalse(DiscordianChronology.INSTANCE.isLeapYear(1169));
        assertFalse(DiscordianChronology.INSTANCE.isLeapYear(1168));
        assertFalse(DiscordianChronology.INSTANCE.isLeapYear(1167));
        assertTrue(DiscordianChronology.INSTANCE.isLeapYear(1166));
        assertFalse(DiscordianChronology.INSTANCE.isLeapYear(1165));
        assertFalse(DiscordianChronology.INSTANCE.isLeapYear(1164));
        assertFalse(DiscordianChronology.INSTANCE.isLeapYear(1163));
        assertTrue(DiscordianChronology.INSTANCE.isLeapYear(1162));
        assertFalse(DiscordianChronology.INSTANCE.isLeapYear(1161));
        assertFalse(DiscordianChronology.INSTANCE.isLeapYear(1160));
    }

    public static Object[][] data_lengthOfMonth() {
        return new Object[][] {
            {1900, 1, 73},
            {1900, 2, 73},
            {1900, 3, 73},
            {1900, 4, 73},
            {1900, 5, 73},

            {1901, 1, 73},
            {1902, 1, 73},
            {1903, 1, 73},
            {1904, 1, 73},
            {1966, 1, 73},
            {2066, 1, 73},
        };
    }

    @ParameterizedTest
    @MethodSource("data_lengthOfMonth")
    public void test_lengthOfMonth(int year, int month, int length) {
        assertEquals(length, DiscordianDate.of(year, month, 1).lengthOfMonth());
    }

    @Test
    public void test_lengthOfMonth_specific() {
        assertEquals(1, DiscordianDate.of(3178, 0, 0).lengthOfMonth());
        assertEquals(73, DiscordianDate.of(3178, 1, 1).lengthOfMonth());
        assertEquals(73, DiscordianDate.of(3178, 1, 73).lengthOfMonth());
    }

    //-----------------------------------------------------------------------
    // era, prolepticYear and dateYearDay
    //-----------------------------------------------------------------------
    @Test
    public void test_era_loop() {
        for (int year = 1; year < 200; year++) {
            DiscordianDate base = DiscordianChronology.INSTANCE.date(year, 1, 1);
            assertEquals(year, base.get(YEAR));
            assertEquals(DiscordianEra.YOLD, base.getEra());
            assertEquals(year, base.get(YEAR_OF_ERA));
            DiscordianDate eraBased = DiscordianChronology.INSTANCE.date(DiscordianEra.YOLD, year, 1, 1);
            assertEquals(base, eraBased);
        }
    }

    @Test
    public void test_era_yearDay_loop() {
        for (int year = 1; year < 200; year++) {
            DiscordianDate base = DiscordianChronology.INSTANCE.dateYearDay(year, 1);
            assertEquals(year, base.get(YEAR));
            assertEquals(DiscordianEra.YOLD, base.getEra());
            assertEquals(year, base.get(YEAR_OF_ERA));
            DiscordianDate eraBased = DiscordianChronology.INSTANCE.dateYearDay(DiscordianEra.YOLD, year, 1);
            assertEquals(base, eraBased);
        }
    }

    @Test
    public void test_prolepticYear_specific() {
        assertEquals(4, DiscordianChronology.INSTANCE.prolepticYear(DiscordianEra.YOLD, 4));
        assertEquals(3, DiscordianChronology.INSTANCE.prolepticYear(DiscordianEra.YOLD, 3));
        assertEquals(2, DiscordianChronology.INSTANCE.prolepticYear(DiscordianEra.YOLD, 2));
        assertEquals(1, DiscordianChronology.INSTANCE.prolepticYear(DiscordianEra.YOLD, 1));
    }

    @Test
    public void test_prolepticYear_badEra() {
        assertThrows(ClassCastException.class, () -> DiscordianChronology.INSTANCE.prolepticYear(IsoEra.CE, 4));
    }

    @Test
    public void test_Chronology_eraOf() {
        assertEquals(DiscordianEra.YOLD, DiscordianChronology.INSTANCE.eraOf(1));
    }

    @Test
    public void test_Chronology_eraOf_invalid() {
        assertThrows(DateTimeException.class, () -> DiscordianChronology.INSTANCE.eraOf(2));
        assertThrows(DateTimeException.class, () -> DiscordianChronology.INSTANCE.eraOf(0));
    }

    @Test
    public void test_Chronology_eras() {
        List<Era> eras = DiscordianChronology.INSTANCE.eras();
        assertEquals(1, eras.size());
        assertTrue(eras.contains(DiscordianEra.YOLD));
    }

    //-----------------------------------------------------------------------
    // Chronology.range
    //-----------------------------------------------------------------------
    @Test
    public void test_Chronology_range() {
        assertEquals(ValueRange.of(0, 1, 0, 5), DiscordianChronology.INSTANCE.range(ALIGNED_DAY_OF_WEEK_IN_MONTH));
        assertEquals(ValueRange.of(0, 1, 0, 5), DiscordianChronology.INSTANCE.range(ALIGNED_DAY_OF_WEEK_IN_YEAR));
        assertEquals(ValueRange.of(0, 1, 0, 15), DiscordianChronology.INSTANCE.range(ALIGNED_WEEK_OF_MONTH));
        assertEquals(ValueRange.of(0, 1, 0, 73), DiscordianChronology.INSTANCE.range(ALIGNED_WEEK_OF_YEAR));
        assertEquals(ValueRange.of(0, 1, 0, 5), DiscordianChronology.INSTANCE.range(DAY_OF_WEEK));
        assertEquals(ValueRange.of(0, 1, 0, 73), DiscordianChronology.INSTANCE.range(DAY_OF_MONTH));
        assertEquals(ValueRange.of(1, 365, 366), DiscordianChronology.INSTANCE.range(DAY_OF_YEAR));
        assertEquals(
                ValueRange.of(DiscordianDate.ofYearDay(1, 1).toEpochDay(), DiscordianDate.ofYearDay(999_999, 365).toEpochDay()),
                DiscordianChronology.INSTANCE.range(EPOCH_DAY));
        assertEquals(ValueRange.of(1, 1), DiscordianChronology.INSTANCE.range(ERA));
        assertEquals(ValueRange.of(0, 1, 0, 5), DiscordianChronology.INSTANCE.range(MONTH_OF_YEAR));
        assertEquals(ValueRange.of(5, 999_999 * 5L + 5 - 1), DiscordianChronology.INSTANCE.range(PROLEPTIC_MONTH));
        assertEquals(ValueRange.of(1, 999_999), DiscordianChronology.INSTANCE.range(YEAR));
        assertEquals(ValueRange.of(1, 999_999), DiscordianChronology.INSTANCE.range(YEAR_OF_ERA));
    }

    //-----------------------------------------------------------------------
    // DiscordianDate.range
    //-----------------------------------------------------------------------
    public static Object[][] data_ranges() {
        return new Object[][] {
            // St Tibs is in its own month, so (0 to 0) or (1 to 73)
            {2010, 0, 0, DAY_OF_MONTH, 0, 0},
            {2010, 1, 23, DAY_OF_MONTH, 1, 73},
            {2010, 2, 23, DAY_OF_MONTH, 1, 73},
            {2010, 3, 23, DAY_OF_MONTH, 1, 73},
            {2010, 4, 23, DAY_OF_MONTH, 1, 73},
            {2010, 5, 23, DAY_OF_MONTH, 1, 73},
            // Day of year is an ordinal count including St Tibs
            {2010, 0, 0, DAY_OF_YEAR, 1, 366},
            {2010, 1, 23, DAY_OF_YEAR, 1, 366},
            {2011, 2, 23, DAY_OF_YEAR, 1, 365},
            // St Tibs is in its own month, so (0 to 0) or (1 to 5)
            {2010, 0, 0, MONTH_OF_YEAR, 0, 0},
            {2010, 1, 1, MONTH_OF_YEAR, 1, 5},
            {2011, 1, 23, MONTH_OF_YEAR, 1, 5},
            // St Tibs is in its own month, so (0 to 0) or (1 to 5)
            {2010, 0, 0, ALIGNED_DAY_OF_WEEK_IN_MONTH, 0, 0},
            {2010, 1, 23, ALIGNED_DAY_OF_WEEK_IN_MONTH, 1, 5},
            {2010, 1, 59, ALIGNED_DAY_OF_WEEK_IN_MONTH, 1, 5},
            {2010, 1, 60, ALIGNED_DAY_OF_WEEK_IN_MONTH, 1, 5},
            // St Tibs is in its own week, so (0 to 0) or (1 to 5)
            {2010, 0, 0, ALIGNED_DAY_OF_WEEK_IN_YEAR, 0, 0},
            {2010, 1, 23, ALIGNED_DAY_OF_WEEK_IN_YEAR, 1, 5},
            {2010, 1, 59, ALIGNED_DAY_OF_WEEK_IN_YEAR, 1, 5},
            {2010, 1, 60, ALIGNED_DAY_OF_WEEK_IN_YEAR, 1, 5},
            {2011, 1, 23, ALIGNED_DAY_OF_WEEK_IN_YEAR, 1, 5},
            // St Tibs is in its own month, so (0 to 0) or (1 to 15)
            {2010, 0, 0, ALIGNED_WEEK_OF_MONTH, 0, 0},
            {2010, 1, 23, ALIGNED_WEEK_OF_MONTH, 1, 15},
            // St Tibs is in its own week, so (0 to 0) or (1 to 73)
            {2010, 0, 0, ALIGNED_WEEK_OF_YEAR, 0, 0},
            {2010, 1, 23, ALIGNED_WEEK_OF_YEAR, 1, 73},
            {2011, 1, 23, ALIGNED_WEEK_OF_YEAR, 1, 73},
            // St Tibs is in its own week, so (0 to 0) or (1 to 5)
            {2010, 0, 0, DAY_OF_WEEK, 0, 0},
            {2010, 1, 1, DAY_OF_WEEK, 1, 5},
            {2010, 1, 60, DAY_OF_WEEK, 1, 5},
            {2011, 1, 1, DAY_OF_WEEK, 1, 5},
            {2010, 0, 0, ALIGNED_WEEK_OF_MONTH, 0, 0},
            {2011, 5, 73, ALIGNED_WEEK_OF_MONTH, 1, 15},
            {2011, 5, 73, ALIGNED_WEEK_OF_YEAR, 1, 73},
            {2011, 5, 73, ALIGNED_DAY_OF_WEEK_IN_MONTH, 1, 5},
            {2011, 5, 73, DAY_OF_YEAR, 1, 365},
            {2012, 5, 73, DAY_OF_YEAR, 1, 365},
        };
    }

    @ParameterizedTest
    @MethodSource("data_ranges")
    public void test_range(int year, int month, int dom, TemporalField field, int expectedMin, int expectedMax) {
        assertEquals(ValueRange.of(expectedMin, expectedMax), DiscordianDate.of(year, month, dom).range(field));
    }

    @Test
    public void test_range_unsupported() {
        assertThrows(UnsupportedTemporalTypeException.class, () -> DiscordianDate.of(2012, 5, 30).range(MINUTE_OF_DAY));
    }

    @Test
    public void test_fields_rangeAndWithRoundTrip() {
        TemporalField[] fields = {
            DAY_OF_WEEK, ALIGNED_DAY_OF_WEEK_IN_MONTH, ALIGNED_DAY_OF_WEEK_IN_YEAR, DAY_OF_MONTH, DAY_OF_YEAR,
            EPOCH_DAY, ALIGNED_WEEK_OF_MONTH, ALIGNED_WEEK_OF_YEAR, MONTH_OF_YEAR, PROLEPTIC_MONTH,
            YEAR_OF_ERA, YEAR, ERA};
        DiscordianDate date = DiscordianDate.of(2009, 1, 1);
        for (int i = 0; i < 5 * 366; i++) {
            for (TemporalField field : fields) {
                long value = date.getLong(field);
                assertTrue(date.range(field).isValidValue(value), date + " " + field + " " + value);
                assertTrue(CHRONOLOGY.range((ChronoField) field).isValidValue(value), date + " " + field + " " + value);
                assertEquals(date, date.with(field, value), date + " " + field);
            }
            date = date.plus(1, DAYS);
        }
    }

    //-----------------------------------------------------------------------
    // DiscordianDate.getLong
    //-----------------------------------------------------------------------
    public static Object[][] data_getLong() {
        return new Object[][] {
            {2014, 1, 26, DAY_OF_WEEK, 1},
            {2014, 1, 26, DAY_OF_MONTH, 26},
            {2014, 1, 26, DAY_OF_YEAR, 26},
            {2014, 1, 26, ALIGNED_DAY_OF_WEEK_IN_MONTH, 1},
            {2014, 1, 26, ALIGNED_WEEK_OF_MONTH, 6},
            {2014, 1, 26, ALIGNED_DAY_OF_WEEK_IN_YEAR, 1},
            {2014, 1, 26, ALIGNED_WEEK_OF_YEAR, 6},
            {2014, 1, 26, MONTH_OF_YEAR, 1},
            {2014, 1, 26, PROLEPTIC_MONTH, 2014 * 5 + 1 - 1},
            {2014, 1, 26, YEAR, 2014},
            {2014, 1, 26, ERA, 1},

            {2014, 5, 26, DAY_OF_WEEK, 3},
            {2014, 5, 26, DAY_OF_MONTH, 26},
            {2014, 5, 26, DAY_OF_YEAR, 1 + 73 + 73 + 73 + 73 + 26},
            {2014, 5, 26, ALIGNED_DAY_OF_WEEK_IN_MONTH, 1},
            {2014, 5, 26, ALIGNED_WEEK_OF_MONTH, 6},
            {2014, 5, 26, ALIGNED_DAY_OF_WEEK_IN_YEAR, 3},
            {2014, 5, 26, ALIGNED_WEEK_OF_YEAR, 64},
            {2014, 5, 26, MONTH_OF_YEAR, 5},
            {2014, 5, 26, PROLEPTIC_MONTH, 2014 * 5 + 5 - 1},
            {2014, 5, 26, YEAR, 2014},
            {2014, 5, 26, ERA, 1},
            {1, 5, 8, ERA, 1},

            {2014, 0, 0, DAY_OF_WEEK, 0},
            {2014, 0, 0, DAY_OF_MONTH, 0},
            {2014, 0, 0, DAY_OF_YEAR, 60},
            {2014, 0, 0, ALIGNED_DAY_OF_WEEK_IN_MONTH, 0},
            {2014, 0, 0, ALIGNED_WEEK_OF_MONTH, 0},
            {2014, 0, 0, ALIGNED_DAY_OF_WEEK_IN_YEAR, 0},
            {2014, 0, 0, ALIGNED_WEEK_OF_YEAR, 0},
            {2014, 0, 0, MONTH_OF_YEAR, 0},
            {2014, 0, 0, PROLEPTIC_MONTH, 2014 * 5 + 1 - 1},
            {2014, 0, 0, YEAR, 2014},
            {2014, 0, 0, ERA, 1},

            // after St. Tib's Day in a leap year, day-of-year counts it but weeks do not
            {2014, 1, 59, DAY_OF_YEAR, 59},
            {2014, 1, 60, DAY_OF_YEAR, 61},
            {2013, 1, 60, DAY_OF_YEAR, 60},
            {2014, 1, 60, DAY_OF_WEEK, 5},
            {2014, 1, 60, ALIGNED_DAY_OF_WEEK_IN_YEAR, 5},
            {2014, 1, 60, ALIGNED_WEEK_OF_YEAR, 12},
            {2014, 1, 61, DAY_OF_WEEK, 1},
            {2014, 1, 61, ALIGNED_WEEK_OF_YEAR, 13},
            // month and year aligned days of week differ after the first month
            {2014, 2, 1, DAY_OF_WEEK, 4},
            {2014, 2, 1, ALIGNED_DAY_OF_WEEK_IN_MONTH, 1},
            {2014, 2, 1, ALIGNED_WEEK_OF_YEAR, 15},
            {2014, 2, 1, ALIGNED_WEEK_OF_MONTH, 1},
        };
    }

    @ParameterizedTest
    @MethodSource("data_getLong")
    public void test_getLong(int year, int month, int dom, TemporalField field, long expected) {
        assertEquals(expected, DiscordianDate.of(year, month, dom).getLong(field));
    }

    @Test
    public void test_getLong_unsupported() {
        assertThrows(UnsupportedTemporalTypeException.class, () -> DiscordianDate.of(2012, 1, 30).getLong(MINUTE_OF_DAY));
    }

    //-----------------------------------------------------------------------
    // DiscordianDate.with
    //-----------------------------------------------------------------------
    public static Object[][] data_with() {
        return new Object[][] {
            {2014, 5, 26, DAY_OF_WEEK, 1, 2014, 5, 24},
            {2014, 5, 26, DAY_OF_WEEK, 3, 2014, 5, 26},
            {2014, 5, 26, DAY_OF_MONTH, 31, 2014, 5, 31},
            {2014, 5, 26, DAY_OF_MONTH, 26, 2014, 5, 26},
            {2014, 5, 26, DAY_OF_YEAR, 365, 2014, 5, 72},
            {2014, 5, 26, DAY_OF_YEAR, 319, 2014, 5, 26},
            {2014, 5, 26, ALIGNED_DAY_OF_WEEK_IN_MONTH, 3, 2014, 5, 28},
            {2014, 5, 26, ALIGNED_DAY_OF_WEEK_IN_MONTH, 1, 2014, 5, 26},
            {2014, 5, 26, ALIGNED_WEEK_OF_MONTH, 1, 2014, 5, 1},
            {2014, 5, 26, ALIGNED_WEEK_OF_MONTH, 6, 2014, 5, 26},
            {2014, 5, 26, ALIGNED_DAY_OF_WEEK_IN_YEAR, 2, 2014, 5, 25},
            {2014, 5, 26, ALIGNED_DAY_OF_WEEK_IN_YEAR, 3, 2014, 5, 26},
            {2014, 5, 26, ALIGNED_WEEK_OF_YEAR, 23, 2014, 2, 40},
            {2014, 5, 26, ALIGNED_WEEK_OF_YEAR, 64, 2014, 5, 26},
            {2014, 5, 26, MONTH_OF_YEAR, 4, 2014, 4, 26},
            {2014, 5, 26, MONTH_OF_YEAR, 5, 2014, 5, 26},
            {2014, 5, 26, PROLEPTIC_MONTH, 2013 * 5 + 3 - 1, 2013, 3, 26},
            {2014, 5, 26, PROLEPTIC_MONTH, 2014 * 5 + 5 - 1, 2014, 5, 26},
            {2014, 5, 26, YEAR, 2012, 2012, 5, 26},
            {2014, 5, 26, YEAR, 2014, 2014, 5, 26},
            {2014, 5, 26, YEAR_OF_ERA, 2012, 2012, 5, 26},
            {2014, 5, 26, YEAR_OF_ERA, 2014, 2014, 5, 26},
            {2014, 5, 26, ERA, 1, 2014, 5, 26},

            // St. Tib's Day behaves as day 59 for other values, see test_with_fromStTibs
            {2014, 0, 0, ALIGNED_DAY_OF_WEEK_IN_MONTH, 0, 2014, 0, 0},
            {2014, 0, 0, ALIGNED_DAY_OF_WEEK_IN_YEAR, 0, 2014, 0, 0},
            {2014, 0, 0, ALIGNED_WEEK_OF_MONTH, 0, 2014, 0, 0},
            {2014, 0, 0, ALIGNED_WEEK_OF_YEAR, 0, 2014, 0, 0},
            {2014, 0, 0, DAY_OF_WEEK, 0, 2014, 0, 0},
            {2014, 0, 0, DAY_OF_WEEK, 4, 2014, 1, 59},
            {2014, 0, 0, DAY_OF_WEEK, 5, 2014, 1, 60},
            {2014, 0, 0, DAY_OF_MONTH, 0, 2014, 0, 0},
            {2014, 0, 0, DAY_OF_MONTH, 3, 2014, 1, 3},
            {2014, 0, 0, MONTH_OF_YEAR, 0, 2014, 0, 0},
            {2014, 0, 0, MONTH_OF_YEAR, 1, 2014, 1, 59},
            {2014, 0, 0, MONTH_OF_YEAR, 2, 2014, 2, 59},
            {2014, 0, 0, YEAR, 2014, 2014, 0, 0},
            {2014, 0, 0, YEAR, 2013, 2013, 1, 59},
            {2014, 0, 0, YEAR, 2015, 2015, 1, 59},
            {2014, 0, 0, YEAR, 2018, 2018, 0, 0},
            {2014, 0, 0, YEAR_OF_ERA, 2018, 2018, 0, 0},
            {2014, 0, 0, YEAR_OF_ERA, 2013, 2013, 1, 59},
            {2014, 0, 0, PROLEPTIC_MONTH, 2018 * 5, 2018, 1, 59},
            {2014, 0, 0, ERA, 1, 2014, 0, 0},
            {2014, 0, 0, DAY_OF_YEAR, 60, 2014, 0, 0},
            {2014, 0, 0, DAY_OF_YEAR, 61, 2014, 1, 60},

            // moving to and from St. Tib's Day skips it as a logical day
            {2014, 1, 59, DAY_OF_WEEK, 5, 2014, 1, 60},
            {2014, 1, 60, DAY_OF_WEEK, 4, 2014, 1, 59},
            {2014, 1, 55, ALIGNED_WEEK_OF_YEAR, 13, 2014, 1, 65},
            {2014, 1, 65, ALIGNED_WEEK_OF_YEAR, 11, 2014, 1, 55},
            {2014, 1, 55, ALIGNED_WEEK_OF_MONTH, 13, 2014, 1, 65},
            {2013, 1, 55, ALIGNED_WEEK_OF_YEAR, 13, 2013, 1, 65},
            // aligned month fields overflow into the next month
            {2014, 1, 54, ALIGNED_WEEK_OF_MONTH, 15, 2014, 2, 1},
            {2013, 1, 54, ALIGNED_WEEK_OF_MONTH, 15, 2013, 2, 1},
            {2014, 1, 73, ALIGNED_DAY_OF_WEEK_IN_MONTH, 4, 2014, 2, 1},
            // month and year aligned days of week differ after the first month
            {2014, 2, 1, DAY_OF_WEEK, 5, 2014, 2, 2},
            {2014, 2, 1, ALIGNED_DAY_OF_WEEK_IN_MONTH, 5, 2014, 2, 5},

            {2014, 3, 31, DAY_OF_YEAR, 60, 2014, 0, 0},
            {2013, 3, 31, DAY_OF_YEAR, 60, 2013, 1, 60},
            {2013, 1, 60, YEAR, 2014, 2014, 1, 60},
        };
    }

    @Test
    public void test_with_fromStTibs() {
        // St. Tib's Day is replaced by day 59, which is day-of-week 4 of week 12 (the 12th week of month 1)
        DiscordianDate tibs = DiscordianDate.of(2014, 0, 0);
        for (int v = 1; v <= 5; v++) {
            int logicalDay = 58 + (v - 4);
            for (TemporalField field : new TemporalField[] {DAY_OF_WEEK, ALIGNED_DAY_OF_WEEK_IN_MONTH, ALIGNED_DAY_OF_WEEK_IN_YEAR}) {
                assertEquals(DiscordianDate.of(2014, 1, logicalDay + 1), tibs.with(field, v), field + " " + v);
            }
        }
        for (int v = 1; v <= 73; v++) {
            int logicalDay = 58 + (v - 12) * 5;
            assertEquals(DiscordianDate.of(2014, logicalDay / 73 + 1, logicalDay % 73 + 1), tibs.with(ALIGNED_WEEK_OF_YEAR, v), "week " + v);
            if (v <= 15) {
                assertEquals(DiscordianDate.of(2014, logicalDay / 73 + 1, logicalDay % 73 + 1), tibs.with(ALIGNED_WEEK_OF_MONTH, v), "week " + v);
            }
        }
    }

    @Test
    public void test_with_fieldRoundTrip_allDates() {
        // setting a field must give a date with that value, and setting a day-of-week keeps the week (and vice versa)
        TemporalField[] fields = {DAY_OF_WEEK, ALIGNED_DAY_OF_WEEK_IN_YEAR, ALIGNED_WEEK_OF_YEAR, DAY_OF_MONTH, MONTH_OF_YEAR};
        for (int year : new int[] {2013, 2014}) {
            DiscordianDate date = DiscordianDate.of(year, 1, 1);
            for (int i = 0; i < date.lengthOfYear(); i++) {
                for (TemporalField field : fields) {
                    long max = CHRONOLOGY.range((ChronoField) field).getMaximum();
                    for (long v = 1; v <= max; v++) {
                        DiscordianDate result = date.with(field, v);
                        String message = date + " " + field + " " + v + " -> " + result;
                        assertEquals(v, result.getLong(field), message);
                        assertEquals(date.get(YEAR), result.get(YEAR), message);
                        if (date.getLong(MONTH_OF_YEAR) != 0) {
                            if (field == DAY_OF_WEEK || field == ALIGNED_DAY_OF_WEEK_IN_YEAR) {
                                assertEquals(date.getLong(ALIGNED_WEEK_OF_YEAR), result.getLong(ALIGNED_WEEK_OF_YEAR), message);
                            } else if (field == ALIGNED_WEEK_OF_YEAR) {
                                assertEquals(date.getLong(DAY_OF_WEEK), result.getLong(DAY_OF_WEEK), message);
                            }
                        }
                    }
                }
                date = date.plus(1, DAYS);
            }
        }
    }

    @ParameterizedTest
    @MethodSource("data_with")
    public void test_with_TemporalField(int year, int month, int dom,
            TemporalField field, long value,
            int expectedYear, int expectedMonth, int expectedDom) {
        assertEquals(DiscordianDate.of(expectedYear, expectedMonth, expectedDom), DiscordianDate.of(year, month, dom).with(field, value));
    }

    public static Object[][] data_with_bad() {
        return new Object[][] {
            {2013, 1, 1, DAY_OF_WEEK, 0},
            {2013, 1, 1, DAY_OF_WEEK, 6},
            {2014, 1, 1, DAY_OF_WEEK, -1},
            {2014, 1, 1, DAY_OF_WEEK, 6},

            {2013, 1, 1, DAY_OF_MONTH, 0},
            {2013, 1, 1, DAY_OF_MONTH, 74},
            {2014, 1, 1, DAY_OF_MONTH, -1},
            {2014, 1, 1, DAY_OF_MONTH, 74},

            {2013, 1, 1, DAY_OF_YEAR, 0},
            {2014, 1, 1, DAY_OF_YEAR, 0},
            {2013, 1, 1, DAY_OF_YEAR, 367},
            {2014, 1, 1, DAY_OF_YEAR, 367},

            {2013, 1, 1, MONTH_OF_YEAR, 0},
            {2013, 1, 1, MONTH_OF_YEAR, 6},
            {2014, 1, 1, MONTH_OF_YEAR, -1},
            {2014, 1, 1, MONTH_OF_YEAR, 6},
        };
    }

    @ParameterizedTest
    @MethodSource("data_with_bad")
    public void test_with_TemporalField_badValue(int year, int month, int dom, TemporalField field, long value) {
        assertThrows(DateTimeException.class, () -> DiscordianDate.of(year, month, dom).with(field, value));
    }

    @Test
    public void test_with_TemporalField_unsupported() {
        assertThrows(UnsupportedTemporalTypeException.class, () -> DiscordianDate.of(2012, 5, 30).with(MINUTE_OF_DAY, 0));
    }

    //-----------------------------------------------------------------------
    // DiscordianDate.with(TemporalAdjuster)
    //-----------------------------------------------------------------------
    @Test
    public void test_adjust1() {
        DiscordianDate base = DiscordianDate.of(2014, 0, 0);
        DiscordianDate test = base.with(TemporalAdjusters.lastDayOfMonth());
        assertEquals(DiscordianDate.of(2014, 0, 0), test);
    }

    @Test
    public void test_adjust2() {
        DiscordianDate base = DiscordianDate.of(2012, 2, 23);
        DiscordianDate test = base.with(TemporalAdjusters.lastDayOfMonth());
        assertEquals(DiscordianDate.of(2012, 2, 73), test);
    }

    //-----------------------------------------------------------------------
    // DiscordianDate.with(Local*)
    //-----------------------------------------------------------------------
    @Test
    public void test_adjust_toLocalDate() {
        DiscordianDate discordian = DiscordianDate.of(2000, 1, 4);
        DiscordianDate test = discordian.with(LocalDate.of(2012, 7, 6));
        assertEquals(DiscordianDate.of(3178, 3, 41), test);
    }

    @Test
    public void test_adjust_toMonth() {
        DiscordianDate discordian = DiscordianDate.of(2000, 1, 4);
        assertThrows(DateTimeException.class, () -> discordian.with(Month.APRIL));
    }

    //-----------------------------------------------------------------------
    // LocalDate.with(DiscordianDate)
    //-----------------------------------------------------------------------
    @Test
    public void test_LocalDate_adjustToDiscordianDate() {
        DiscordianDate discordian = DiscordianDate.of(3178, 3, 41);
        LocalDate test = LocalDate.MIN.with(discordian);
        assertEquals(LocalDate.of(2012, 7, 6), test);
    }

    @Test
    public void test_LocalDateTime_adjustToDiscordianDate() {
        DiscordianDate discordian = DiscordianDate.of(3178, 3, 41);
        LocalDateTime test = LocalDateTime.MIN.with(discordian);
        assertEquals(LocalDateTime.of(2012, 7, 6, 0, 0), test);
    }

    //-----------------------------------------------------------------------
    // DiscordianDate.plus
    //-----------------------------------------------------------------------
    public static Object[][] data_plus() {
        return new Object[][] {
            {2014, 5, 26, 0, DAYS, 2014, 5, 26},
            {2014, 5, 26, 8, DAYS, 2014, 5, 34},
            {2014, 5, 26, -3, DAYS, 2014, 5, 23},
            {2014, 5, 26, 0, WEEKS, 2014, 5, 26},
            {2014, 5, 26, 3, WEEKS, 2014, 5, 41},
            {2014, 5, 26, -5, WEEKS, 2014, 5, 1},
            {2014, 5, 26, 0, MONTHS, 2014, 5, 26},
            {2014, 5, 26, 3, MONTHS, 2015, 3, 26},
            {2014, 5, 26, -5, MONTHS, 2013, 5, 26},
            {2014, 5, 26, 0, YEARS, 2014, 5, 26},
            {2014, 5, 26, 3, YEARS, 2017, 5, 26},
            {2014, 5, 26, -5, YEARS, 2009, 5, 26},
            {2014, 5, 26, 0, DECADES, 2014, 5, 26},
            {2014, 5, 26, 3, DECADES, 2044, 5, 26},
            {2014, 5, 26, -5, DECADES, 1964, 5, 26},
            {2014, 5, 26, 0, CENTURIES, 2014, 5, 26},
            {2014, 5, 26, 3, CENTURIES, 2314, 5, 26},
            {2014, 5, 26, -5, CENTURIES, 1514, 5, 26},
            {2014, 5, 26, 0, MILLENNIA, 2014, 5, 26},
            {2014, 5, 26, 3, MILLENNIA, 5014, 5, 26},
            {2014, 5, 26, -1, MILLENNIA, 2014 - 1000, 5, 26},
        };
    }

    public static Object[][] data_plus_leap() {
        return new Object[][] {
            {2014, 0, 0, 0, DAYS, 2014, 0, 0},
            {2014, 0, 0, 8, DAYS, 2014, 1, 67},
            {2014, 0, 0, -3, DAYS, 2014, 1, 57},
            {2014, 0, 0, 0, WEEKS, 2014, 0, 0},
            {2014, 0, 0, 3, WEEKS, 2014, 2, 1},
            {2014, 0, 0, -5, WEEKS, 2014, 1, 34},
            {2014, 0, 0, 73 * 4, WEEKS, 2018, 0, 0},
            {2014, 0, 0, 0, MONTHS, 2014, 0, 0},
            {2014, 0, 0, 3, MONTHS, 2014, 4, 59},
            {2014, 0, 0, -5, MONTHS, 2013, 1, 59},
            {2014, 0, 0, 20, MONTHS, 2018, 0, 0},
            {2014, 0, 0, 0, YEARS, 2014, 0, 0},
            {2014, 0, 0, 3, YEARS, 2017, 1, 59},
            {2014, 0, 0, -5, YEARS, 2009, 1, 59},
            {2014, 0, 0, 4, YEARS, 2018, 0, 0},
        };
    }

    public static Object[][] data_minus_leap() {
        return new Object[][] {
            {2014, 0, 0, 0, DAYS, 2014, 0, 0},
            {2014, 1, 52, 8, DAYS, 2014, 0, 0},
            {2014, 1, 62, -3, DAYS, 2014, 0, 0},
            {2014, 0, 0, 0, WEEKS, 2014, 0, 0},
            {2014, 1, 44, 3, WEEKS, 2014, 0, 0},
            {2014, 2, 11, -5, WEEKS, 2014, 0, 0},
            {2010, 0, 0, 73 * 4, WEEKS, 2014, 0, 0},
            {2014, 0, 0, 0, MONTHS, 2014, 0, 0},
            {2013, 3, 59, 3, MONTHS, 2014, 0, 0},
            {2015, 1, 59, -5, MONTHS, 2014, 0, 0},
            {2010, 0, 0, 20, MONTHS, 2014, 0, 0},
            {2014, 0, 0, 0, YEARS, 2014, 0, 0},
            {2011, 1, 59, 3, YEARS, 2014, 0, 0},
            {2019, 1, 59, -5, YEARS, 2014, 0, 0},
                {2010, 0, 0, 4, YEARS, 2014, 0, 0},
        };
    }

    @ParameterizedTest
    @MethodSource("data_plus")
    public void test_plus_TemporalUnit(int year, int month, int dom,
            long amount, TemporalUnit unit,
            int expectedYear, int expectedMonth, int expectedDom) {
        assertEquals(DiscordianDate.of(expectedYear, expectedMonth, expectedDom), DiscordianDate.of(year, month, dom).plus(amount, unit));
    }

    @ParameterizedTest
    @MethodSource("data_plus_leap")
    public void test_plus_leap_TemporalUnit(int year, int month, int dom,
            long amount, TemporalUnit unit,
            int expectedYear, int expectedMonth, int expectedDom) {
        assertEquals(DiscordianDate.of(expectedYear, expectedMonth, expectedDom), DiscordianDate.of(year, month, dom).plus(amount, unit));
    }

    @ParameterizedTest
    @MethodSource("data_plus")
    public void test_minus_TemporalUnit(
            int expectedYear, int expectedMonth, int expectedDom,
            long amount, TemporalUnit unit,
            int year, int month, int dom) {
        assertEquals(DiscordianDate.of(expectedYear, expectedMonth, expectedDom), DiscordianDate.of(year, month, dom).minus(amount, unit));
    }

    @ParameterizedTest
    @MethodSource("data_minus_leap")
    public void test_minus_leap_TemporalUnit(
            int expectedYear, int expectedMonth, int expectedDom,
            long amount, TemporalUnit unit,
            int year, int month, int dom) {
        assertEquals(DiscordianDate.of(expectedYear, expectedMonth, expectedDom), DiscordianDate.of(year, month, dom).minus(amount, unit));
    }

    @Test
    public void test_plus_TemporalUnit_unsupported() {
        assertThrows(UnsupportedTemporalTypeException.class, () -> DiscordianDate.of(2012, 5, 30).plus(0, MINUTES));
    }

    //-----------------------------------------------------------------------
    // DiscordianDate.until
    //-----------------------------------------------------------------------
    public static Object[][] data_until() {
        return new Object[][] {
                {2014, 5, 26, 2014, 5, 26, DAYS, 0},
                {2014, 5, 26, 2014, 5, 32, DAYS, 6},
                {2014, 5, 26, 2014, 5, 20, DAYS, -6},
                {2014, 5, 26, 2014, 5, 26, WEEKS, 0},
                {2014, 5, 26, 2014, 5, 30, WEEKS, 0},
                {2014, 5, 26, 2014, 5, 31, WEEKS, 1},
                {2014, 5, 26, 2014, 5, 26, MONTHS, 0},
                {2014, 5, 26, 2015, 1, 25, MONTHS, 0},
                {2014, 5, 26, 2015, 1, 26, MONTHS, 1},
                {2014, 5, 26, 2014, 5, 26, YEARS, 0},
                {2014, 5, 26, 2015, 5, 25, YEARS, 0},
                {2014, 5, 26, 2015, 5, 26, YEARS, 1},
                {2014, 5, 26, 2014, 5, 26, DECADES, 0},
                {2014, 5, 26, 2024, 5, 25, DECADES, 0},
                {2014, 5, 26, 2024, 5, 26, DECADES, 1},
                {2014, 5, 26, 2014, 5, 26, CENTURIES, 0},
                {2014, 5, 26, 2114, 5, 25, CENTURIES, 0},
                {2014, 5, 26, 2114, 5, 26, CENTURIES, 1},
                {2014, 5, 26, 2014, 5, 26, MILLENNIA, 0},
                {2014, 5, 26, 3014, 5, 25, MILLENNIA, 0},
                {2014, 5, 26, 3014, 5, 26, MILLENNIA, 1},
                {2013, 5, 26, 3014, 5, 26, ERAS, 0},

                // days are physical days, so the leap day is counted
                {2014, 1, 59, 2014, 1, 64, DAYS, 6},
                {2014, 1, 59, 2014, 1, 60, DAYS, 2},
                {2014, 1, 59, 2014, 0, 0, DAYS, 1},
                {2014, 0, 0, 2014, 1, 60, DAYS, 1},
                {2014, 0, 0, 2014, 0, 0, DAYS, 0},
                {2014, 0, 0, 2014, 1, 59, DAYS, -1},
                {2014, 1, 60, 2014, 0, 0, DAYS, -1},
                {2014, 1, 60, 2014, 1, 59, DAYS, -2},
                {2014, 1, 60, 2014, 1, 55, DAYS, -6},
                // weeks are logical weeks, so the leap day is not counted, and as a start date it behaves as just after the 59th
                {2014, 1, 59, 2014, 1, 69, WEEKS, 2},
                {2014, 1, 59, 2014, 1, 68, WEEKS, 1},
                {2014, 1, 59, 2014, 1, 64, WEEKS, 1},
                {2014, 1, 59, 2014, 1, 63, WEEKS, 0},  // 5 physical days, but not a full logical week
                {2014, 1, 59, 2014, 1, 60, WEEKS, 0},
                {2014, 1, 59, 2014, 0, 0, WEEKS, 0},
                {2014, 1, 59, 2014, 1, 59, WEEKS, 0},
                {2014, 1, 59, 2014, 1, 55, WEEKS, 0},
                {2014, 1, 59, 2014, 1, 54, WEEKS, -1},

                {2014, 0, 0, 2014, 1, 69, WEEKS, 1},
                {2014, 0, 0, 2014, 1, 68, WEEKS, 1},
                {2014, 0, 0, 2014, 1, 64, WEEKS, 0},  // 5 physical days from St.Tibs, but not a full logical week
                {2014, 0, 0, 2014, 1, 60, WEEKS, 0},
                {2014, 0, 0, 2014, 0, 0, WEEKS, 0},
                {2014, 0, 0, 2014, 1, 55, WEEKS, 0},
                {2014, 0, 0, 2014, 1, 54, WEEKS, -1},
                {2014, 0, 0, 2014, 1, 49, WEEKS, -2},

                {2014, 1, 60, 2014, 1, 65, WEEKS, 1},
                {2014, 1, 60, 2014, 1, 64, WEEKS, 0},
                {2014, 1, 60, 2014, 1, 56, WEEKS, 0},  // 5 physical days, but not a full logical week
                {2014, 1, 60, 2014, 1, 55, WEEKS, -1},

                {2014, 1, 54, 2014, 0, 0, WEEKS, 1},  // 1 week until the 59th
                {2014, 1, 55, 2014, 0, 0, WEEKS, 0},  // 5 physical days, but not a full logical week
                {2014, 1, 64, 2014, 0, 0, WEEKS, 0},  // 5 physical days, but not a full logical week
                {2014, 1, 65, 2014, 0, 0, WEEKS, -1}, // 1 week until the 60th
                // months are logical months, so the leap day is not counted unless it is the start or end date
                {2013, 5, 60, 2014, 1, 59, MONTHS, 0},
                {2013, 5, 60, 2014, 0, 0, MONTHS, 0},
                {2013, 5, 60, 2014, 1, 60, MONTHS, 1},

                {2013, 5, 59, 2014, 1, 58, MONTHS, 0},
                {2013, 5, 59, 2014, 1, 59, MONTHS, 1},
                {2013, 5, 59, 2014, 0, 0, MONTHS, 1},
                {2013, 5, 59, 2014, 1, 60, MONTHS, 1},

                {2014, 2, 59, 2014, 1, 60, MONTHS, 0},
                {2014, 2, 59, 2014, 0, 0, MONTHS, 0},
                {2014, 2, 59, 2014, 1, 59, MONTHS, -1},

                {2010, 0, 0, 2014, 1, 59, MONTHS, 19},
                {2010, 0, 0, 2014, 0, 0, MONTHS, 20},
                {2010, 0, 0, 2014, 1, 60, MONTHS, 20},

                {2014, 0, 0, 2010, 1, 60, MONTHS, -19},
                {2014, 0, 0, 2010, 0, 0, MONTHS, -20},
                {2014, 0, 0, 2010, 1, 59, MONTHS, -20},

                {2014, 0, 0, 2014, 0, 0, MONTHS, 0},
                {2014, 0, 0, 2014, 2, 58, MONTHS, 0},
                {2014, 0, 0, 2014, 2, 59, MONTHS, 0},  // St.Tibs behaves as the 59th, like 31st January to 28th February
                {2014, 0, 0, 2014, 2, 60, MONTHS, 1},
                {2014, 0, 0, 2013, 5, 61, MONTHS, 0},
                {2014, 0, 0, 2013, 5, 60, MONTHS, 0},
                {2014, 0, 0, 2013, 5, 59, MONTHS, -1},

                {2014, 2, 60, 2014, 1, 61, MONTHS, 0},
                {2014, 2, 60, 2014, 1, 60, MONTHS, -1},
                {2014, 2, 60, 2014, 0, 0, MONTHS, -1},

                // years are logical years, so the leap day is not counted unless it is the start or end date
                {2014, 0, 0, 2014, 0, 0, YEARS, 0},
                {2014, 0, 0, 2015, 1, 58, YEARS, 0},
                {2014, 0, 0, 2015, 1, 59, YEARS, 0},  // St.Tibs behaves as the 59th, like 31st January to 28th February
                {2014, 0, 0, 2015, 1, 60, YEARS, 1},

                {2013, 1, 59, 2014, 0, 0, YEARS, 1},
                {2013, 1, 60, 2014, 0, 0, YEARS, 0},
                {2015, 1, 59, 2014, 0, 0, YEARS, 0},
                {2015, 1, 60, 2014, 0, 0, YEARS, -1},

                {2013, 1, 60, 2014, 1, 60, YEARS, 1},
                {2014, 0, 0, 2013, 1, 59, YEARS, -1},
                {2014, 0, 0, 2013, 1, 60, YEARS, 0},
                {2018, 0, 0, 2014, 0, 0, YEARS, -4},
                {2014, 0, 0, 2018, 0, 0, YEARS, 4},
        };
    }

    public static Object[][] data_until_period() {
        return new Object[][] {
            {2014, 5, 26, 2014, 5, 26, 0, 0, 0},
            {2014, 5, 26, 2014, 5, 32, 0, 0, 6},
            {2014, 5, 26, 2014, 5, 20, 0, 0, -6},
            {2014, 5, 26, 2014, 5, 30, 0, 0, 4},
            {2014, 5, 26, 2014, 5, 31, 0, 0, 5},
            {2014, 5, 26, 2015, 1, 25, 0, 0, 72},
            {2014, 5, 26, 2015, 1, 26, 0, 1, 0},
            {2014, 5, 26, 2015, 5, 25, 0, 4, 72},
            {2014, 5, 26, 2015, 5, 26, 1, 0, 0},
            {2014, 5, 26, 2024, 5, 25, 9, 4, 72},
            {2014, 5, 26, 2024, 5, 26, 10, 0, 0},

            {2014, 1, 59, 2014, 1, 60, 0, 0, 2},
            {2014, 1, 59, 2014, 0, 0, 0, 0, 1},
            {2014, 0, 0, 2014, 1, 60, 0, 0, 1},
            {2014, 1, 60, 2014, 1, 55, 0, 0, -6},
            {2014, 1, 60, 2014, 1, 59, 0, 0, -2},
            {2014, 0, 0, 2014, 1, 54, 0, 0, -6},
            {2014, 0, 0, 2014, 1, 65, 0, 0, 6},
            {2014, 1, 55, 2014, 0, 0, 0, 0, 5},
            {2014, 1, 64, 2014, 0, 0, 0, 0, -5},
            {2014, 0, 0, 2014, 2, 59, 0, 1, 0},
            {2014, 0, 0, 2014, 2, 60, 0, 1, 1},
            {2014, 2, 60, 2014, 0, 0, 0, -1, -1},
            {2014, 2, 59, 2014, 0, 0, 0, 0, -73},
            {2013, 5, 59, 2014, 0, 0, 0, 1, 1},
            {2013, 5, 60, 2014, 0, 0, 0, 0, 73},
            {2013, 5, 60, 2014, 1, 60, 0, 1, 0},
            {2014, 0, 0, 2015, 1, 59, 1, 0, 0},
            {2014, 0, 0, 2015, 1, 60, 1, 0, 1},
            {2013, 1, 60, 2014, 0, 0, 0, 4, 73},
            {2013, 1, 59, 2014, 0, 0, 1, 0, 1},
            {2013, 1, 60, 2014, 1, 60, 1, 0, 0},
            {2014, 0, 0, 2013, 1, 59, -1, 0, 0},
            {2014, 0, 0, 2013, 1, 60, 0, -4, -72},
            {2015, 1, 60, 2014, 0, 0, -1, 0, -1},
            {2015, 1, 59, 2014, 0, 0, 0, -4, -73},
            {2018, 0, 0, 2014, 0, 0, -4, 0, 0},
            {2014, 0, 0, 2018, 0, 0, 4, 0, 0},
        };
    }

    @ParameterizedTest
    @MethodSource("data_until")
    public void test_until_TemporalUnit(
            int year1, int month1, int dom1,
            int year2, int month2, int dom2,
            TemporalUnit unit, long expected) {
        DiscordianDate start = DiscordianDate.of(year1, month1, dom1);
        DiscordianDate end = DiscordianDate.of(year2, month2, dom2);
        assertEquals(expected, start.until(end, unit));
    }

    @ParameterizedTest
    @MethodSource("data_until_period")
    public void test_until_end(
            int year1, int month1, int dom1,
            int year2, int month2, int dom2,
            int yearPeriod, int monthPeriod, int domPeriod) {
        DiscordianDate start = DiscordianDate.of(year1, month1, dom1);
        DiscordianDate end = DiscordianDate.of(year2, month2, dom2);
        ChronoPeriod expectedPeriod = DiscordianChronology.INSTANCE.period(yearPeriod, monthPeriod, domPeriod);
        assertEquals(end, start.plus(expectedPeriod));
        assertEquals(end, start.plus(start.until(end)));
    }

    @Test
    public void test_until_roundTrip_bothDirections() {
        long base = LocalDate.of(2011, 1, 1).toEpochDay();
        for (int s = 0; s < 250; s++) {
            DiscordianDate start = DiscordianDate.ofEpochDay(base + s);
            for (int i = -400; i <= 400; i++) {
                DiscordianDate end = DiscordianDate.ofEpochDay(base + s + i);
                assertEquals(end, start.plus(start.until(end)), start + " -> " + end);
            }
        }
    }

    @Test
    public void test_until_TemporalUnit_unsupported() {
        DiscordianDate start = DiscordianDate.of(2012, 1, 30);
        DiscordianDate end = DiscordianDate.of(2012, 2, 1);
        assertThrows(UnsupportedTemporalTypeException.class, () -> start.until(end, MINUTES));
    }

    //-----------------------------------------------------------------------
    @Test
    public void test_plus_Period() {
        assertEquals(DiscordianDate.of(2015, 2, 29), DiscordianDate.of(2014, 5, 26).plus(DiscordianChronology.INSTANCE.period(0, 2, 3)));
    }

    @Test
    public void test_plus_Period_ISO() {
        assertThrows(DateTimeException.class, () -> DiscordianDate.of(2014, 5, 26).plus(Period.ofMonths(2)));
    }

    @Test
    public void test_minus_Period() {
        assertEquals(DiscordianDate.of(2014, 3, 23), DiscordianDate.of(2014, 5, 26).minus(DiscordianChronology.INSTANCE.period(0, 2, 3)));
    }

    @Test
    public void test_minus_Period_ISO() {
        assertThrows(DateTimeException.class, () -> DiscordianDate.of(2014, 5, 26).minus(Period.ofMonths(2)));
    }

    //-----------------------------------------------------------------------
    // equals() / hashCode()
    //-----------------------------------------------------------------------
    @Test
    public void test_equals_and_hashCode() {
        new EqualsTester()
            .addEqualityGroup(DiscordianDate.of(2000, 1, 3), DiscordianDate.of(2000, 1, 3))
            .addEqualityGroup(DiscordianDate.of(2000, 1, 4), DiscordianDate.of(2000, 1, 4))
            .addEqualityGroup(DiscordianDate.of(2000, 2, 3), DiscordianDate.of(2000, 2, 3))
            .addEqualityGroup(DiscordianDate.of(2001, 1, 3), DiscordianDate.of(2001, 1, 3))
            .testEquals();
    }

    //-----------------------------------------------------------------------
    // toString()
    //-----------------------------------------------------------------------
    public static Object[][] data_toString() {
        return new Object[][] {
            {DiscordianDate.of(1, 1, 1), "Discordian YOLD 1-1-01"},
            {DiscordianDate.of(2012, 5, 23), "Discordian YOLD 2012-5-23"},
            {DiscordianDate.of(2014, 0, 0), "Discordian YOLD 2014 St. Tib's Day"},
        };
    }

    @ParameterizedTest
    @MethodSource("data_toString")
    public void test_toString(DiscordianDate discordian, String expected) {
        assertEquals(expected, discordian.toString());
    }

    //-----------------------------------------------------------------------
    @Test
    public void test_until_stTibsMultipleOfFourYears() {
        DiscordianDate tibs = DiscordianDate.of(2014, 0, 0);
        DiscordianDate before = DiscordianDate.of(2018, 1, 59);
        assertEquals(3, tibs.until(before, YEARS));
        assertEquals(before, tibs.plus(tibs.until(before)));
        DiscordianDate earlier = DiscordianDate.of(2010, 1, 60);
        assertEquals(earlier, tibs.plus(tibs.until(earlier)));
    }

    public static Object[][] data_resolveWeeks() {
        return new Object[][] {
            // year, week-of-year, day-of-week -> year, month, day
            {2013, 1, 1, 2013, 1, 1},
            {2013, 12, 4, 2013, 1, 59},
            {2013, 12, 5, 2013, 1, 60},
            {2014, 12, 4, 2014, 1, 59},
            {2014, 12, 5, 2014, 1, 60},
            {2014, 13, 1, 2014, 1, 61},
            {2014, 73, 5, 2014, 5, 73},
            {2013, 73, 5, 2013, 5, 73},
        };
    }

    @ParameterizedTest
    @MethodSource("data_resolveWeeks")
    public void test_resolve_weekOfYear(int year, int week, int dow, int expYear, int expMonth, int expDom) {
        DiscordianDate expected = DiscordianDate.of(expYear, expMonth, expDom);
        for (ResolverStyle style : ResolverStyle.values()) {
            Map<TemporalField, Long> fields = new HashMap<>();
            fields.put(YEAR, (long) year);
            fields.put(ALIGNED_WEEK_OF_YEAR, (long) week);
            fields.put(DAY_OF_WEEK, (long) dow);
            assertEquals(expected, DiscordianChronology.INSTANCE.resolveDate(fields, style));
            fields.put(YEAR, (long) year);
            fields.put(ALIGNED_WEEK_OF_YEAR, (long) week);
            fields.put(ALIGNED_DAY_OF_WEEK_IN_YEAR, (long) dow);
            assertEquals(expected, DiscordianChronology.INSTANCE.resolveDate(fields, style));
        }
    }

    @Test
    public void test_resolve_weekFields_stTibsDay() {
        for (ResolverStyle style : ResolverStyle.values()) {
            Map<TemporalField, Long> fields = new HashMap<>();
            fields.put(YEAR, 2014L);
            fields.put(ALIGNED_WEEK_OF_YEAR, 0L);
            fields.put(DAY_OF_WEEK, 0L);
            assertEquals(DiscordianDate.of(2014, 0, 0), DiscordianChronology.INSTANCE.resolveDate(fields, style));
            fields.put(YEAR, 2014L);
            fields.put(MONTH_OF_YEAR, 0L);
            fields.put(ALIGNED_WEEK_OF_MONTH, 0L);
            fields.put(ALIGNED_DAY_OF_WEEK_IN_MONTH, 0L);
            fields.remove(ALIGNED_WEEK_OF_YEAR);
            fields.remove(DAY_OF_WEEK);
            assertEquals(DiscordianDate.of(2014, 0, 0), DiscordianChronology.INSTANCE.resolveDate(fields, style));
        }
        Map<TemporalField, Long> nonLeap = new HashMap<>();
        nonLeap.put(YEAR, 2013L);
        nonLeap.put(ALIGNED_WEEK_OF_YEAR, 0L);
        nonLeap.put(DAY_OF_WEEK, 0L);
        assertThrows(DateTimeException.class, () -> DiscordianChronology.INSTANCE.resolveDate(nonLeap, ResolverStyle.SMART));
    }

    @Test
    public void test_resolve_weekOfMonth() {
        Map<TemporalField, Long> fields = new HashMap<>();
        fields.put(YEAR, 2014L);
        fields.put(MONTH_OF_YEAR, 1L);
        fields.put(ALIGNED_WEEK_OF_MONTH, 13L);
        fields.put(ALIGNED_DAY_OF_WEEK_IN_MONTH, 1L);
        assertEquals(DiscordianDate.of(2014, 1, 61), DiscordianChronology.INSTANCE.resolveDate(new HashMap<>(fields), ResolverStyle.STRICT));
        // week 15 day 4 is day 74, which is in the next month
        fields.put(ALIGNED_WEEK_OF_MONTH, 15L);
        fields.put(ALIGNED_DAY_OF_WEEK_IN_MONTH, 4L);
        assertEquals(DiscordianDate.of(2014, 2, 1), DiscordianChronology.INSTANCE.resolveDate(new HashMap<>(fields), ResolverStyle.SMART));
        assertThrows(DateTimeException.class, () -> DiscordianChronology.INSTANCE.resolveDate(new HashMap<>(fields), ResolverStyle.STRICT));
    }

    @Test
    public void test_range_limits() {
        assertEquals(DiscordianDate.MIN, DiscordianDate.of(1, 1, 1));
        assertEquals(DiscordianDate.MAX, DiscordianDate.of(999_999, 5, 73));
        RangeLimitAssertions.assertNarrowRangeLimits(DiscordianChronology.INSTANCE, DiscordianDate.MIN, DiscordianDate.MAX);
        assertThrows(DateTimeException.class, () -> DiscordianDate.ofYearDay(0, 1));
        assertThrows(DateTimeException.class, () -> DiscordianDate.ofYearDay(1_000_000, 1));
    }
}
