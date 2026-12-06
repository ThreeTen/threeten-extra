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
import static org.junit.jupiter.api.Assertions.assertNull;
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
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Test.
 */
@SuppressWarnings({"static-method"})
public class TestInternationalFixedChronology {

    public static final InternationalFixedChronology CHRONOLOGY = InternationalFixedChronology.INSTANCE;

    private static InternationalFixedDate ifc(int year, int month, int day) {
        return InternationalFixedDate.of(year, month, day);
    }

    private static @Nullable InternationalFixedDate[] ifcArray(@Nullable InternationalFixedDate... dates) {
        return dates;
    }

    //-----------------------------------------------------------------------
    // Chronology.of(String)
    //-----------------------------------------------------------------------
    @Test
    public void test_chronology() {
        Chronology chrono = Chronology.of("Ifc");
        assertNotNull(chrono);
        assertEquals(CHRONOLOGY, chrono);
        assertEquals("Ifc", chrono.getId());
        assertNull(chrono.getCalendarType());
    }

    //-----------------------------------------------------------------------
    // resolveDate() with aligned weeks and days
    //-----------------------------------------------------------------------
    private static final long[] DAYS_OF_WEEK = {-1, 0, 1, 7, 8, 9};

    @Test
    public void test_resolve_alignedWeekAndDay() {
        // a short week, Year Day week, Leap Day week, a non-leap year week 24, and the first week of a month
        // each array holds the result for day-of-week -1, 0, 1, 7, 8, 9 and null where an exception is expected
        assertWeek(2014, 5, 4,
                ifcArray(null, null, ifc(2014, 5, 22), ifc(2014, 5, 28), null, null),
                ifcArray(null, ifc(2014, 6, 1), ifc(2014, 5, 22), ifc(2014, 5, 28), null, null),
                ifcArray(ifc(2014, 5, 20), ifc(2014, 5, 21), ifc(2014, 5, 22), ifc(2014, 5, 28), ifc(2014, 6, 1), ifc(2014, 6, 2)));
        assertWeek(2014, 13, 4,
                ifcArray(null, ifc(2014, 13, 29), ifc(2014, 13, 22), ifc(2014, 13, 28), null, null),
                ifcArray(null, ifc(2014, 13, 29), ifc(2014, 13, 22), ifc(2014, 13, 28), null, null),
                ifcArray(ifc(2014, 13, 20), ifc(2014, 13, 29), ifc(2014, 13, 22), ifc(2014, 13, 28), ifc(2014, 13, 29), ifc(2015, 1, 1)));
        assertWeek(2012, 13, 4,
                ifcArray(null, ifc(2012, 13, 29), ifc(2012, 13, 22), ifc(2012, 13, 28), null, null),
                ifcArray(null, ifc(2012, 13, 29), ifc(2012, 13, 22), ifc(2012, 13, 28), null, null),
                ifcArray(ifc(2012, 13, 20), ifc(2012, 13, 29), ifc(2012, 13, 22), ifc(2012, 13, 28), ifc(2012, 13, 29), ifc(2013, 1, 1)));
        assertWeek(2012, 6, 4,
                ifcArray(null, ifc(2012, 6, 29), ifc(2012, 6, 22), ifc(2012, 6, 28), null, null),
                ifcArray(null, ifc(2012, 6, 29), ifc(2012, 6, 22), ifc(2012, 6, 28), null, null),
                ifcArray(ifc(2012, 6, 20), ifc(2012, 6, 29), ifc(2012, 6, 22), ifc(2012, 6, 28), ifc(2012, 6, 29), ifc(2012, 7, 1)));
        assertWeek(2014, 6, 4,
                ifcArray(null, null, ifc(2014, 6, 22), ifc(2014, 6, 28), null, null),
                ifcArray(null, ifc(2014, 7, 1), ifc(2014, 6, 22), ifc(2014, 6, 28), null, null),
                ifcArray(ifc(2014, 6, 20), ifc(2014, 6, 21), ifc(2014, 6, 22), ifc(2014, 6, 28), ifc(2014, 7, 1), ifc(2014, 7, 2)));
        assertWeek(2014, 2, 1,
                ifcArray(null, null, ifc(2014, 2, 1), ifc(2014, 2, 7), null, null),
                ifcArray(null, ifc(2014, 2, 8), ifc(2014, 2, 1), ifc(2014, 2, 7), null, null),
                ifcArray(ifc(2014, 1, 27), ifc(2014, 1, 28), ifc(2014, 2, 1), ifc(2014, 2, 7), ifc(2014, 2, 8), ifc(2014, 2, 9)));
    }

    @Test
    public void test_resolve_alignedWeek_outOfRange() {
        for (boolean aligned : new boolean[] {true, false}) {
            assertThrows(DateTimeException.class, () -> resolve(ResolverStyle.STRICT, 2014, 14, 4, aligned, 1));
            assertThrows(DateTimeException.class, () -> resolve(ResolverStyle.SMART, 2014, 14, 4, aligned, 1));
            assertEquals(ifc(2015, 1, 22), resolve(ResolverStyle.LENIENT, 2014, 14, 4, aligned, 1));
            assertThrows(DateTimeException.class, () -> resolve(ResolverStyle.SMART, 2014, 5, 5, aligned, 3));
            assertEquals(ifc(2014, 6, 3), resolve(ResolverStyle.LENIENT, 2014, 5, 5, aligned, 3));
        }
    }

    @Test
    public void test_resolve_alignedWeekAndDay_roundTrip() {
        for (ResolverStyle style : ResolverStyle.values()) {
            for (boolean aligned : new boolean[] {true, false}) {
                for (int year : new int[] {2012, 2014}) {
                    InternationalFixedDate start = ifc(year, 1, 1);
                    for (int i = 0; i < start.lengthOfYear(); i++) {
                        InternationalFixedDate d = start.plus(i, DAYS);
                        long dow = d.get(DAY_OF_WEEK);
                        assertEquals(d, resolve(style, year, d.get(MONTH_OF_YEAR), d.get(ALIGNED_WEEK_OF_MONTH), aligned, dow), d.toString());
                        assertEquals(d, resolve(style, year, null, d.get(ALIGNED_WEEK_OF_YEAR), aligned, dow), d.toString());
                        // year form with a month present: the month must be left unresolved for cross-checking
                        Map<TemporalField, Long> fields = fields(
                                YEAR, year,
                                MONTH_OF_YEAR, d.get(MONTH_OF_YEAR),
                                ALIGNED_WEEK_OF_YEAR, d.get(ALIGNED_WEEK_OF_YEAR),
                                aligned ? ALIGNED_DAY_OF_WEEK_IN_YEAR : DAY_OF_WEEK, dow);
                        assertEquals(d, CHRONOLOGY.resolveDate(fields, style), d.toString());
                        assertEquals((long) d.get(MONTH_OF_YEAR), fields.get(MONTH_OF_YEAR), d.toString());
                    }
                }
            }
        }
    }

    @Test
    public void test_resolve_alignedWeek_monthAndYearFieldsMixed() {
        for (ResolverStyle style : ResolverStyle.values()) {
            for (ChronoField dowField : new ChronoField[] {ALIGNED_DAY_OF_WEEK_IN_YEAR, ALIGNED_DAY_OF_WEEK_IN_MONTH, DAY_OF_WEEK}) {
                Map<TemporalField, Long> fields = fields(
                        YEAR, 2014, MONTH_OF_YEAR, 5, ALIGNED_WEEK_OF_MONTH, 1, ALIGNED_WEEK_OF_YEAR, 17, dowField, 1);
                assertEquals(ifc(2014, 5, 1), CHRONOLOGY.resolveDate(fields, style), style + " " + dowField);
            }
        }
    }

    @Test
    public void test_resolve_alignedWeek_monthWeekWithYearDayOfWeek() {
        for (ResolverStyle style : ResolverStyle.values()) {
            Map<TemporalField, Long> fields = fields(
                    YEAR, 2014, MONTH_OF_YEAR, 5, ALIGNED_WEEK_OF_MONTH, 1, ALIGNED_DAY_OF_WEEK_IN_YEAR, 1);
            assertNull(CHRONOLOGY.resolveDate(fields, style), style.toString());
            assertEquals(4, fields.size(), style.toString());
        }
    }

    @Test
    public void test_resolve_alignedWeek_prolepticMonth() {
        long pMonth = 2014 * 13L + 13 - 1;
        for (ResolverStyle style : ResolverStyle.values()) {
            for (ChronoField dowField : new ChronoField[] {ALIGNED_DAY_OF_WEEK_IN_MONTH, DAY_OF_WEEK}) {
                Map<TemporalField, Long> fields = fields(PROLEPTIC_MONTH, pMonth, ALIGNED_WEEK_OF_MONTH, 4, dowField, 0);
                assertEquals(ifc(2014, 13, 29), CHRONOLOGY.resolveDate(fields, style), style.toString());
            }
        }
        Map<TemporalField, Long> fields = fields(PROLEPTIC_MONTH, pMonth, YEAR, 2013, ALIGNED_WEEK_OF_MONTH, 4, DAY_OF_WEEK, 1);
        assertThrows(DateTimeException.class, () -> CHRONOLOGY.resolveDate(fields, ResolverStyle.SMART));
    }

    @Test
    public void test_resolve_alignedWeek_yearOfEra() {
        for (ResolverStyle style : ResolverStyle.values()) {
            Map<TemporalField, Long> fieldsNoEra = fields(
                    YEAR_OF_ERA, 2014, MONTH_OF_YEAR, 5, ALIGNED_WEEK_OF_MONTH, 1, ALIGNED_DAY_OF_WEEK_IN_MONTH, 1);
            if (style == ResolverStyle.STRICT) {
                assertNull(CHRONOLOGY.resolveDate(fieldsNoEra, style));
                assertEquals(2014L, fieldsNoEra.get(YEAR_OF_ERA));
            } else {
                assertEquals(ifc(2014, 5, 1), CHRONOLOGY.resolveDate(fieldsNoEra, style), style.toString());
            }
            Map<TemporalField, Long> fieldsEra1 = fields(
                    YEAR_OF_ERA, 2014, ERA, 1, MONTH_OF_YEAR, 5, ALIGNED_WEEK_OF_MONTH, 1, ALIGNED_DAY_OF_WEEK_IN_MONTH, 1);
            assertEquals(ifc(2014, 5, 1), CHRONOLOGY.resolveDate(fieldsEra1, style), style.toString());
            Map<TemporalField, Long> fieldsEra0 = fields(
                    YEAR_OF_ERA, 2014, ERA, 0, MONTH_OF_YEAR, 5, ALIGNED_WEEK_OF_MONTH, 1, ALIGNED_DAY_OF_WEEK_IN_MONTH, 1);
            assertThrows(DateTimeException.class, () -> CHRONOLOGY.resolveDate(fieldsEra0, style), style.toString());
        }
    }

    @Test
    public void test_resolve_alignedWeek_epochDayPrecedence() {
        for (ResolverStyle style : ResolverStyle.values()) {
            Map<TemporalField, Long> fields = fields(
                    YEAR, 2014,
                    MONTH_OF_YEAR, 5,
                    ALIGNED_WEEK_OF_MONTH, 1,
                    ALIGNED_DAY_OF_WEEK_IN_MONTH, 1,
                    EPOCH_DAY, ifc(2014, 6, 1).toEpochDay());
            assertEquals(ifc(2014, 6, 1), CHRONOLOGY.resolveDate(fields, style), style.toString());
        }
    }

    // builds a mutable map from alternating field and value arguments
    private static Map<TemporalField, Long> fields(Object... fieldsAndValues) {
        Map<TemporalField, Long> fields = new HashMap<>();
        for (int i = 0; i < fieldsAndValues.length; i += 2) {
            fields.put((TemporalField) fieldsAndValues[i], ((Number) fieldsAndValues[i + 1]).longValue());
        }
        return fields;
    }

    // checks the month form and the year form, with both the aligned and the plain day-of-week field
    private static void assertWeek(
            int year,
            int month,
            int week,
            @Nullable InternationalFixedDate[] strict,
            @Nullable InternationalFixedDate[] smart,
            @Nullable InternationalFixedDate[] lenient) {
        ResolverStyle[] styles = {ResolverStyle.STRICT, ResolverStyle.SMART, ResolverStyle.LENIENT};
        InternationalFixedDate[][] expected = {strict, smart, lenient};
        for (int s = 0; s < styles.length; s++) {
            ResolverStyle style = styles[s];
            for (int i = 0; i < DAYS_OF_WEEK.length; i++) {
                long dow = DAYS_OF_WEEK[i];
                for (boolean aligned : new boolean[] {true, false}) {
                    @Nullable Integer[] months = {month, null};
                    for (Integer m : months) {
                        int w = m != null ? week : (month - 1) * 4 + week;
                        String msg = year + "-" + month + " week " + week + " dow " + dow + " " + style + " aligned=" + aligned + " month=" + (m != null);
                        if (expected[s][i] == null) {
                            assertThrows(DateTimeException.class, () -> resolve(style, year, m, w, aligned, dow), msg);
                        } else {
                            assertEquals(expected[s][i], resolve(style, year, m, w, aligned, dow), msg);
                        }
                    }
                }
            }
        }
    }

    // resolves the month form if month is not null, otherwise the year form
    private static @Nullable InternationalFixedDate resolve(
            ResolverStyle style, int year, @Nullable Integer month, int week, boolean alignedDayOfWeek, long dow) {
        Map<TemporalField, Long> fields = new HashMap<>();
        fields.put(YEAR, (long) year);
        if (month != null) {
            fields.put(MONTH_OF_YEAR, (long) month);
        }
        fields.put(month != null ? ALIGNED_WEEK_OF_MONTH : ALIGNED_WEEK_OF_YEAR, (long) week);
        fields.put(alignedDayOfWeek ? (month != null ? ALIGNED_DAY_OF_WEEK_IN_MONTH : ALIGNED_DAY_OF_WEEK_IN_YEAR) : DAY_OF_WEEK, dow);
        return CHRONOLOGY.resolveDate(fields, style);
    }

    //-----------------------------------------------------------------------
    // creation, toLocalDate()
    //-----------------------------------------------------------------------
    public static Object[][] data_samples() {
        return new Object[][] {
                {ifc(1, 1, 1), LocalDate.of(1, 1, 1)},
                {ifc(1, 1, 2), LocalDate.of(1, 1, 2)},

                {ifc(1, 6, 27), LocalDate.of(1, 6, 16)},
                {ifc(1, 6, 28), LocalDate.of(1, 6, 17)},
                {ifc(1, 7, 1), LocalDate.of(1, 6, 18)},
                {ifc(1, 7, 2), LocalDate.of(1, 6, 19)},

                {ifc(1, 13, 28), LocalDate.of(1, 12, 30)},
                {ifc(1, 13, 27), LocalDate.of(1, 12, 29)},
                {ifc(1, 13, 29), LocalDate.of(1, 12, 31)},
                {ifc(2, 1, 1), LocalDate.of(2, 1, 1)},

                {ifc(4, 6, 27), LocalDate.of(4, 6, 15)},
                {ifc(4, 6, 28), LocalDate.of(4, 6, 16)},
                {ifc(4, 6, 29), LocalDate.of(4, 6, 17)},
                {ifc(4, 7, 1), LocalDate.of(4, 6, 18)},
                {ifc(4, 7, 2), LocalDate.of(4, 6, 19)},

                {ifc(4, 13, 28), LocalDate.of(4, 12, 30)},
                {ifc(4, 13, 27), LocalDate.of(4, 12, 29)},
                {ifc(4, 13, 29), LocalDate.of(4, 12, 31)},
                {ifc(5, 1, 1), LocalDate.of(5, 1, 1)},

                {ifc(100, 6, 27), LocalDate.of(100, 6, 16)},
                {ifc(100, 6, 28), LocalDate.of(100, 6, 17)},
                {ifc(100, 7, 1), LocalDate.of(100, 6, 18)},
                {ifc(100, 7, 2), LocalDate.of(100, 6, 19)},

                {ifc(400, 6, 27), LocalDate.of(400, 6, 15)},
                {ifc(400, 6, 28), LocalDate.of(400, 6, 16)},
                {ifc(400, 6, 29), LocalDate.of(400, 6, 17)},
                {ifc(400, 7, 1), LocalDate.of(400, 6, 18)},
                {ifc(400, 7, 2), LocalDate.of(400, 6, 19)},

                {ifc(1582, 9, 28), LocalDate.of(1582, 9, 9)},
                {ifc(1582, 10, 1), LocalDate.of(1582, 9, 10)},
                {ifc(1945, 10, 27), LocalDate.of(1945, 10, 6)},

                {ifc(2012, 6, 15), LocalDate.of(2012, 6, 3)},
                {ifc(2012, 6, 16), LocalDate.of(2012, 6, 4)},

                // Year Day of a leap year immediately preceding a non-leap year
                {ifc(2036, 13, 29), LocalDate.of(2036, 12, 31)},
                {ifc(2037, 1, 1), LocalDate.of(2037, 1, 1)},
                {ifc(2040, 13, 29), LocalDate.of(2040, 12, 31)},
                {ifc(2041, 1, 1), LocalDate.of(2041, 1, 1)},
        };
    }

    @Test
    public void test_dateEpochDay_roundTrip() {
        long start = LocalDate.of(1, 1, 1).toEpochDay();
        long end = LocalDate.of(9999, 12, 31).toEpochDay();
        for (long epochDay = start; epochDay <= end; epochDay++) {
            long ed = epochDay;
            assertEquals(ed, CHRONOLOGY.dateEpochDay(ed).toEpochDay(),
                    () -> "epoch day did not round-trip: " + ed);
        }
    }

    @Test
    public void test_dateEpochDay_yearDay() {
        for (int year = 1; year <= 9999; year++) {
            // Year Day is always 13/29, in leap years and non-leap years alike
            assertEquals(
                    ifc(year, 13, 29),
                    CHRONOLOGY.dateEpochDay(LocalDate.of(year, 12, 31).toEpochDay()),
                    "wrong Year Day for International fixed year " + year);
        }
    }

    @ParameterizedTest
    @MethodSource("data_samples")
    public void test_LocalDate_from_InternationalFixedDate(InternationalFixedDate fixed, LocalDate iso) {
        assertEquals(iso, LocalDate.from(fixed));
    }

    @ParameterizedTest
    @MethodSource("data_samples")
    public void test_InternationalFixedDate_from_LocalDate(InternationalFixedDate fixed, LocalDate iso) {
        assertEquals(fixed, InternationalFixedDate.from(iso));
    }

    @ParameterizedTest
    @MethodSource("data_samples")
    public void test_InternationalFixedDate_chronology_dateEpochDay(InternationalFixedDate fixed, LocalDate iso) {
        assertEquals(fixed, CHRONOLOGY.dateEpochDay(iso.toEpochDay()));
    }

    @ParameterizedTest
    @MethodSource("data_samples")
    public void test_InternationalFixedDate_toEpochDay(InternationalFixedDate fixed, LocalDate iso) {
        assertEquals(iso.toEpochDay(), fixed.toEpochDay());
    }

    @ParameterizedTest
    @MethodSource("data_samples")
    public void test_InternationalFixedDate_until_InternationalFixedDate(InternationalFixedDate fixed, LocalDate iso) {
        assertEquals(CHRONOLOGY.period(0, 0, 0), fixed.until(fixed));
    }

    @ParameterizedTest
    @MethodSource("data_samples")
    public void test_InternationalFixedDate_until_LocalDate(InternationalFixedDate fixed, LocalDate iso) {
        assertEquals(CHRONOLOGY.period(0, 0, 0), fixed.until(iso));
    }

    @ParameterizedTest
    @MethodSource("data_samples")
    public void test_LocalDate_until_InternationalFixedDate(InternationalFixedDate fixed, LocalDate iso) {
        assertEquals(Period.ZERO, iso.until(fixed));
    }

    @ParameterizedTest
    @MethodSource("data_samples")
    public void test_Chronology_date_Temporal(InternationalFixedDate fixed, LocalDate iso) {
        assertEquals(fixed, CHRONOLOGY.date(iso));
    }

    @ParameterizedTest
    @MethodSource("data_samples")
    public void test_plusDays(InternationalFixedDate fixed, LocalDate iso) {
        assertEquals(iso, LocalDate.from(fixed.plus(0, DAYS)));
        assertEquals(iso.plusDays(1), LocalDate.from(fixed.plus(1, DAYS)));
        assertEquals(iso.plusDays(35), LocalDate.from(fixed.plus(35, DAYS)));
        if (LocalDate.ofYearDay(1, 60).isBefore(iso)) {
            assertEquals(iso.plusDays(-1), LocalDate.from(fixed.plus(-1, DAYS)));
            assertEquals(iso.plusDays(-60), LocalDate.from(fixed.plus(-60, DAYS)));
        }
    }

    @ParameterizedTest
    @MethodSource("data_samples")
    public void test_minusDays(InternationalFixedDate fixed, LocalDate iso) {
        assertEquals(iso, LocalDate.from(fixed.minus(0, DAYS)));
        if (LocalDate.ofYearDay(1, 35).isBefore(iso)) {
            assertEquals(iso.minusDays(1), LocalDate.from(fixed.minus(1, DAYS)));
            assertEquals(iso.minusDays(35), LocalDate.from(fixed.minus(35, DAYS)));
        }
        assertEquals(iso.minusDays(-1), LocalDate.from(fixed.minus(-1, DAYS)));
        assertEquals(iso.minusDays(-60), LocalDate.from(fixed.minus(-60, DAYS)));
    }


    @ParameterizedTest
    @MethodSource("data_samples")
    public void test_until_DAYS(InternationalFixedDate fixed, LocalDate iso) {
        assertEquals(0, fixed.until(iso.plusDays(0), DAYS));
        assertEquals(1, fixed.until(iso.plusDays(1), DAYS));
        assertEquals(35, fixed.until(iso.plusDays(35), DAYS));
        if (LocalDate.ofYearDay(1, 40).isBefore(iso)) {
            assertEquals(-40, fixed.until(iso.minusDays(40), DAYS));
        }
    }

    public static Object[][] data_badDates() {
        return new Object[][] {
                {-1, 13, 28},
                {-1, 13, 29},
                {0, 1, 1},

                {1900, -2, 1},
                {1900, 14, 1},
                {1900, 15, 1},

                {1900, 1, -1},
                {1900, 1, 0},
                {1900, 1, 29},

                {1904, -1, -2},
                {1904, -1, 0},
                {1904, -1, 1},

                {1900, -1, 0},
                {1900, -1, -2},

                {1900, 0, -1},
                {1900, 0, 1},
                {1900, 0, 2},

                {1900, 2, 29},
                {1900, 3, 29},
                {1900, 4, 29},
                {1900, 5, 29},
                {1900, 6, 29},
                {1900, 7, 29},
                {1900, 8, 29},
                {1900, 9, 29},
                {1900, 10, 29},
                {1900, 11, 29},
                {1900, 12, 29},
                {1900, 13, 30},
        };
    }

    @ParameterizedTest
    @MethodSource("data_badDates")
    public void test_badDates(int year, int month, int dom) {
        assertThrows(DateTimeException.class, () -> ifc(year, month, dom));
    }

    public static Object[][] data_badLeapDates() {
        return new Object[][] {
                {1},
                {100},
                {200},
                {300},
                {1900}
        };
    }

    @ParameterizedTest
    @MethodSource("data_badLeapDates")
    public void badLeapDayDates(int year) {
        assertThrows(DateTimeException.class, () -> ifc(year, 6, 29));
    }

    @Test
    public void test_chronology_dateYearDay_badDate() {
        assertThrows(DateTimeException.class, () -> CHRONOLOGY.dateYearDay(2001, 366));
    }

    //-----------------------------------------------------------------------
    // isLeapYear()
    //-----------------------------------------------------------------------
    @Test
    public void test_isLeapYear_loop() {
        IntPredicate isLeapYear = year -> {
            return ((year & 3) == 0) && ((year % 100) != 0 || (year % 400) == 0);
        };

        for (int year = 1; year < 500; year++) {
            InternationalFixedDate base = ifc(year, 1, 1);
            assertEquals(isLeapYear.test(year), base.isLeapYear());
            assertEquals(isLeapYear.test(year) ? 366 : 365, base.lengthOfYear());
            assertEquals(isLeapYear.test(year), CHRONOLOGY.isLeapYear(year));
        }
    }

    @Test
    public void test_isLeapYear_specific() {
        assertTrue(CHRONOLOGY.isLeapYear(400));
        assertFalse(CHRONOLOGY.isLeapYear(100));
        assertTrue(CHRONOLOGY.isLeapYear(4));
        assertFalse(CHRONOLOGY.isLeapYear(3));
        assertFalse(CHRONOLOGY.isLeapYear(2));
        assertFalse(CHRONOLOGY.isLeapYear(1));
    }

    //-----------------------------------------------------------------------
    // lengthOfMonth()
    //-----------------------------------------------------------------------
    public static Object[][] data_lengthOfMonth() {
        return new Object[][] {
                {1900, 1, 28, 28},
                {1900, 2, 28, 28},
                {1900, 3, 28, 28},
                {1900, 4, 28, 28},
                {1900, 5, 28, 28},
                {1900, 6, 28, 28},
                {1900, 7, 28, 28},
                {1900, 8, 28, 28},
                {1900, 9, 28, 28},
                {1900, 10, 28, 28},
                {1900, 11, 28, 28},
                {1900, 12, 28, 28},
                {1900, 13, 29, 29},
                {1904, 6, 29, 29},
        };
    }

    @ParameterizedTest
    @MethodSource("data_lengthOfMonth")
    public void test_lengthOfMonth(int year, int month, int day, int length) {
        assertEquals(length, ifc(year, month, day).lengthOfMonth());
    }

    @ParameterizedTest
    @MethodSource("data_lengthOfMonth")
    public void test_lengthOfMonthFirst(int year, int month, int day, int length) {
        assertEquals(length, ifc(year, month, 1).lengthOfMonth());
    }

    @Test
    public void test_lengthOfMonth_specific() {
        assertEquals(29, ifc(1900, 13, 29).lengthOfMonth());
        assertEquals(29, ifc(2000, 13, 29).lengthOfMonth());
        assertEquals(29, ifc(2000, 6, 29).lengthOfMonth());
    }

    @Test
    public void test_era_valid() {
        Era era = CHRONOLOGY.eraOf(1);
        assertNotNull(era);
        assertEquals(1, era.getValue());
    }

    //-----------------------------------------------------------------------
    // data_invalidEraValues()
    //-----------------------------------------------------------------------
    public static Object[][] data_invalidEraValues() {
        return new Object[][] {
                {-1},
                {0},
                {2},
        };
    }

    @ParameterizedTest
    @MethodSource("data_invalidEraValues")
    public void test_era_invalid(int eraValue) {
        assertThrows(DateTimeException.class, () -> CHRONOLOGY.eraOf(eraValue));
    }

    //-----------------------------------------------------------------------
    // era, prolepticYear and dateYearDay
    //-----------------------------------------------------------------------
    @Test
    public void test_era_loop() {
        for (int year = 1; year < 200; year++) {
            InternationalFixedDate base = CHRONOLOGY.date(year, 1, 1);
            assertEquals(year, base.get(YEAR));
            InternationalFixedEra era = InternationalFixedEra.CE;
            assertEquals(era, base.getEra());
            assertEquals(year, base.get(YEAR_OF_ERA));
            InternationalFixedDate eraBased = CHRONOLOGY.date(era, year, 1, 1);
            assertEquals(base, eraBased);
        }
    }

    @Test
    public void test_era_yearDay_loop() {
        for (int year = 1; year < 200; year++) {
            InternationalFixedDate base = CHRONOLOGY.dateYearDay(year, 1);
            assertEquals(year, base.get(YEAR));
            InternationalFixedEra era = InternationalFixedEra.CE;
            assertEquals(era, base.getEra());
            assertEquals(year, base.get(YEAR_OF_ERA));
            InternationalFixedDate eraBased = CHRONOLOGY.dateYearDay(era, year, 1);
            assertEquals(base, eraBased);
        }
    }

    @Test
    public void test_prolepticYear_specific() {
        assertEquals(4, CHRONOLOGY.prolepticYear(InternationalFixedEra.CE, 4));
        assertEquals(3, CHRONOLOGY.prolepticYear(InternationalFixedEra.CE, 3));
        assertEquals(2, CHRONOLOGY.prolepticYear(InternationalFixedEra.CE, 2));
        assertEquals(1, CHRONOLOGY.prolepticYear(InternationalFixedEra.CE, 1));
        assertEquals(2000, CHRONOLOGY.prolepticYear(InternationalFixedEra.CE, 2000));
        assertEquals(1582, CHRONOLOGY.prolepticYear(InternationalFixedEra.CE, 1582));
    }

    public static Object[][] data_prolepticYear_bad() {
        return new Object[][] {
                {-10},
                {-1},
                {0},
        };
    }

    @ParameterizedTest
    @MethodSource("data_prolepticYear_bad")
    public void test_prolepticYearBad(int year) {
        assertThrows(DateTimeException.class, () -> CHRONOLOGY.prolepticYear(InternationalFixedEra.CE, year));
    }

    @Test
    public void test_prolepticYear_badEra() {
        assertThrows(ClassCastException.class, () -> CHRONOLOGY.prolepticYear(IsoEra.CE, 4));
    }

    @Test
    public void test_Chronology_eraOf() {
        assertEquals(InternationalFixedEra.CE, CHRONOLOGY.eraOf(1));
    }

    @Test
    public void test_Chronology_eraOf_invalid() {
        assertThrows(DateTimeException.class, () -> CHRONOLOGY.eraOf(0));
    }

    @Test
    public void test_Chronology_eras() {
        List<Era> eras = CHRONOLOGY.eras();
        assertEquals(1, eras.size());
        assertTrue(eras.contains(InternationalFixedEra.CE));
    }

    //-----------------------------------------------------------------------
    // Chronology.range
    //-----------------------------------------------------------------------
    @Test
    public void test_Chronology_range() {
        assertEquals(ValueRange.of(0, 1, 7, 7), CHRONOLOGY.range(ALIGNED_DAY_OF_WEEK_IN_MONTH));
        assertEquals(ValueRange.of(0, 1, 7, 7), CHRONOLOGY.range(ALIGNED_DAY_OF_WEEK_IN_YEAR));
        assertEquals(ValueRange.of(1, 4), CHRONOLOGY.range(ALIGNED_WEEK_OF_MONTH));
        assertEquals(ValueRange.of(1, 52), CHRONOLOGY.range(ALIGNED_WEEK_OF_YEAR));
        assertEquals(ValueRange.of(0, 1, 7, 7), CHRONOLOGY.range(DAY_OF_WEEK));
        assertEquals(ValueRange.of(1, 28, 29), CHRONOLOGY.range(DAY_OF_MONTH));
        assertEquals(ValueRange.of(1, 365, 366), CHRONOLOGY.range(DAY_OF_YEAR));
        assertEquals(ValueRange.of(1, 1), CHRONOLOGY.range(ERA));
        assertEquals(ValueRange.of(-719_162, 1_000_000 * 365L + 242_499 - 719_528), CHRONOLOGY.range(EPOCH_DAY));
        assertEquals(ValueRange.of(1, 13), CHRONOLOGY.range(MONTH_OF_YEAR));
        assertEquals(ValueRange.of(13, 999_999 * 13L + 12), CHRONOLOGY.range(PROLEPTIC_MONTH));
        assertEquals(ValueRange.of(1, 999_999), CHRONOLOGY.range(YEAR));
        assertEquals(ValueRange.of(1, 999_999), CHRONOLOGY.range(YEAR_OF_ERA));
    }

    //-----------------------------------------------------------------------
    // InternationalFixedDate.range
    //-----------------------------------------------------------------------
    public static Object[][] data_ranges() {
        int leapYear = 2012;
        int nonLeapYear = 2011;
        return new Object[][] {
                // Leap Day and Year Day are members of months
                {leapYear, 6, 29, DAY_OF_MONTH, ValueRange.of(1, 29)},
                {leapYear, 13, 29, DAY_OF_MONTH, ValueRange.of(1, 29)},
                {leapYear, 1, 23, DAY_OF_MONTH, ValueRange.of(1, 28)},
                {leapYear, 2, 23, DAY_OF_MONTH, ValueRange.of(1, 28)},
                {leapYear, 3, 23, DAY_OF_MONTH, ValueRange.of(1, 28)},
                {leapYear, 4, 23, DAY_OF_MONTH, ValueRange.of(1, 28)},
                {leapYear, 5, 23, DAY_OF_MONTH, ValueRange.of(1, 28)},
                {leapYear, 6, 23, DAY_OF_MONTH, ValueRange.of(1, 29)},
                {leapYear, 7, 23, DAY_OF_MONTH, ValueRange.of(1, 28)},
                {leapYear, 8, 23, DAY_OF_MONTH, ValueRange.of(1, 28)},
                {leapYear, 9, 23, DAY_OF_MONTH, ValueRange.of(1, 28)},
                {leapYear, 10, 23, DAY_OF_MONTH, ValueRange.of(1, 28)},
                {leapYear, 11, 23, DAY_OF_MONTH, ValueRange.of(1, 28)},
                {leapYear, 12, 23, DAY_OF_MONTH, ValueRange.of(1, 28)},
                {leapYear, 13, 23, DAY_OF_MONTH, ValueRange.of(1, 29)},
                {nonLeapYear, 6, 23, DAY_OF_MONTH, ValueRange.of(1, 28)},
                {nonLeapYear, 13, 23, DAY_OF_MONTH, ValueRange.of(1, 29)},

                {leapYear, 1, 23, DAY_OF_YEAR, ValueRange.of(1, 366)},
                {nonLeapYear, 13, 23, DAY_OF_YEAR, ValueRange.of(1, 365)},

                {leapYear, 13, 23, MONTH_OF_YEAR, ValueRange.of(1, 13)},
                {nonLeapYear, 13, 23, MONTH_OF_YEAR, ValueRange.of(1, 13)},

                // Leap Day/Year Day counted as long weeks, so (0 to 7), otherwise (1 to 7)
                {leapYear, 1, 23, DAY_OF_WEEK, ValueRange.of(1, 7)},
                {leapYear, 6, 29, DAY_OF_WEEK, ValueRange.of(0, 7)},
                {leapYear, 6, 28, DAY_OF_WEEK, ValueRange.of(0, 7)},
                {leapYear, 6, 22, DAY_OF_WEEK, ValueRange.of(0, 7)},
                {leapYear, 6, 21, DAY_OF_WEEK, ValueRange.of(1, 7)},
                {leapYear, 13, 29, DAY_OF_WEEK, ValueRange.of(0, 7)},
                {leapYear, 13, 28, DAY_OF_WEEK, ValueRange.of(0, 7)},
                {leapYear, 13, 22, DAY_OF_WEEK, ValueRange.of(0, 7)},
                {leapYear, 13, 21, DAY_OF_WEEK, ValueRange.of(1, 7)},
                {nonLeapYear, 1, 23, DAY_OF_WEEK, ValueRange.of(1, 7)},
                {nonLeapYear, 6, 28, DAY_OF_WEEK, ValueRange.of(1, 7)},
                {nonLeapYear, 13, 29, DAY_OF_WEEK, ValueRange.of(0, 7)},
                {nonLeapYear, 13, 28, DAY_OF_WEEK, ValueRange.of(0, 7)},
                {nonLeapYear, 13, 22, DAY_OF_WEEK, ValueRange.of(0, 7)},
                {nonLeapYear, 13, 21, DAY_OF_WEEK, ValueRange.of(1, 7)},

                // Leap Day/Year Day counted as long weeks, so (0 to 7), otherwise (1 to 7)
                {leapYear, 1, 23, ALIGNED_DAY_OF_WEEK_IN_MONTH, ValueRange.of(1, 7)},
                {leapYear, 6, 29, ALIGNED_DAY_OF_WEEK_IN_MONTH, ValueRange.of(0, 7)},
                {leapYear, 6, 28, ALIGNED_DAY_OF_WEEK_IN_MONTH, ValueRange.of(0, 7)},
                {leapYear, 6, 22, ALIGNED_DAY_OF_WEEK_IN_MONTH, ValueRange.of(0, 7)},
                {leapYear, 6, 21, ALIGNED_DAY_OF_WEEK_IN_MONTH, ValueRange.of(1, 7)},
                {leapYear, 13, 29, ALIGNED_DAY_OF_WEEK_IN_MONTH, ValueRange.of(0, 7)},
                {leapYear, 13, 28, ALIGNED_DAY_OF_WEEK_IN_MONTH, ValueRange.of(0, 7)},
                {leapYear, 13, 22, ALIGNED_DAY_OF_WEEK_IN_MONTH, ValueRange.of(0, 7)},
                {leapYear, 13, 21, ALIGNED_DAY_OF_WEEK_IN_MONTH, ValueRange.of(1, 7)},
                {nonLeapYear, 1, 23, ALIGNED_DAY_OF_WEEK_IN_MONTH, ValueRange.of(1, 7)},
                {nonLeapYear, 6, 28, ALIGNED_DAY_OF_WEEK_IN_MONTH, ValueRange.of(1, 7)},
                {nonLeapYear, 13, 29, ALIGNED_DAY_OF_WEEK_IN_MONTH, ValueRange.of(0, 7)},
                {nonLeapYear, 13, 28, ALIGNED_DAY_OF_WEEK_IN_MONTH, ValueRange.of(0, 7)},
                {nonLeapYear, 13, 22, ALIGNED_DAY_OF_WEEK_IN_MONTH, ValueRange.of(0, 7)},
                {nonLeapYear, 13, 21, ALIGNED_DAY_OF_WEEK_IN_MONTH, ValueRange.of(1, 7)},
                // Leap Day/Year Day counted as long weeks, so (0 to 7), otherwise (1 to 7)
                {leapYear, 1, 23, ALIGNED_DAY_OF_WEEK_IN_YEAR, ValueRange.of(1, 7)},
                {leapYear, 6, 29, ALIGNED_DAY_OF_WEEK_IN_YEAR, ValueRange.of(0, 7)},
                {leapYear, 6, 28, ALIGNED_DAY_OF_WEEK_IN_YEAR, ValueRange.of(0, 7)},
                {leapYear, 6, 22, ALIGNED_DAY_OF_WEEK_IN_YEAR, ValueRange.of(0, 7)},
                {leapYear, 6, 21, ALIGNED_DAY_OF_WEEK_IN_YEAR, ValueRange.of(1, 7)},
                {leapYear, 13, 29, ALIGNED_DAY_OF_WEEK_IN_YEAR, ValueRange.of(0, 7)},
                {leapYear, 13, 28, ALIGNED_DAY_OF_WEEK_IN_YEAR, ValueRange.of(0, 7)},
                {leapYear, 13, 22, ALIGNED_DAY_OF_WEEK_IN_YEAR, ValueRange.of(0, 7)},
                {leapYear, 13, 21, ALIGNED_DAY_OF_WEEK_IN_YEAR, ValueRange.of(1, 7)},
                {nonLeapYear, 1, 23, ALIGNED_DAY_OF_WEEK_IN_YEAR, ValueRange.of(1, 7)},
                {nonLeapYear, 6, 28, ALIGNED_DAY_OF_WEEK_IN_YEAR, ValueRange.of(1, 7)},
                {nonLeapYear, 13, 29, ALIGNED_DAY_OF_WEEK_IN_YEAR, ValueRange.of(0, 7)},
                {nonLeapYear, 13, 28, ALIGNED_DAY_OF_WEEK_IN_YEAR, ValueRange.of(0, 7)},
                {nonLeapYear, 13, 22, ALIGNED_DAY_OF_WEEK_IN_YEAR, ValueRange.of(0, 7)},
                {nonLeapYear, 13, 21, ALIGNED_DAY_OF_WEEK_IN_YEAR, ValueRange.of(1, 7)},

                // Leap Day/Year Day counted as long weeks, so always (1 to 4)
                {leapYear, 1, 23, ALIGNED_WEEK_OF_MONTH, ValueRange.of(1, 4)},
                {leapYear, 6, 29, ALIGNED_WEEK_OF_MONTH, ValueRange.of(1, 4)},
                {leapYear, 13, 29, ALIGNED_WEEK_OF_MONTH, ValueRange.of(1, 4)},
                {nonLeapYear, 1, 23, ALIGNED_WEEK_OF_MONTH, ValueRange.of(1, 4)},
                {nonLeapYear, 6, 28, ALIGNED_WEEK_OF_MONTH, ValueRange.of(1, 4)},
                {nonLeapYear, 13, 29, ALIGNED_WEEK_OF_MONTH, ValueRange.of(1, 4)},
                // Leap Day/Year Day counted as long weeks, so always (1 to 52)
                {leapYear, 1, 23, ALIGNED_WEEK_OF_YEAR, ValueRange.of(1, 52)},
                {leapYear, 6, 29, ALIGNED_WEEK_OF_YEAR, ValueRange.of(1, 52)},
                {leapYear, 13, 29, ALIGNED_WEEK_OF_YEAR, ValueRange.of(1, 52)},
                {nonLeapYear, 1, 23, ALIGNED_WEEK_OF_YEAR, ValueRange.of(1, 52)},
                {nonLeapYear, 6, 28, ALIGNED_WEEK_OF_YEAR, ValueRange.of(1, 52)},
                {nonLeapYear, 13, 29, ALIGNED_WEEK_OF_YEAR, ValueRange.of(1, 52)},

                {leapYear, 1, 23, EPOCH_DAY, ValueRange.of(-719_162, 1_000_000 * 365L + 242_499 - 719_528)},
                {leapYear, 1, 23, ERA, ValueRange.of(1, 1)},
                {leapYear, 1, 23, PROLEPTIC_MONTH, ValueRange.of(13, 999_999 * 13L + 12)},
                {leapYear, 1, 23, YEAR, ValueRange.of(1, 999_999)},
                {leapYear, 1, 23, YEAR_OF_ERA, ValueRange.of(1, 999_999)},
        };
    }

    @ParameterizedTest
    @MethodSource("data_ranges")
    public void test_range(int year, int month, int dom, TemporalField field, ValueRange range) {
        assertEquals(range, ifc(year, month, dom).range(field));
    }

    @Test
    public void test_range_unsupported() {
        assertThrows(UnsupportedTemporalTypeException.class, () -> ifc(2012, 6, 28).range(MINUTE_OF_DAY));
    }

    //-----------------------------------------------------------------------
    // InternationalFixedDate.getLong
    //-----------------------------------------------------------------------
    public static Object[][] data_getLong() {
        return new Object[][] {
                {2014, 5, 26, DAY_OF_WEEK, 5},
                {2014, 5, 26, DAY_OF_MONTH, 26},
                {2014, 5, 26, DAY_OF_YEAR, 28 + 28 + 28 + 28 + 26},
                {2014, 5, 26, ALIGNED_DAY_OF_WEEK_IN_MONTH, 5},
                {2014, 5, 26, ALIGNED_WEEK_OF_MONTH, 4},
                {2014, 5, 26, ALIGNED_DAY_OF_WEEK_IN_YEAR, 5},
                {2014, 5, 26, ALIGNED_WEEK_OF_YEAR, 20},
                {2014, 5, 26, MONTH_OF_YEAR, 5},
                {2014, 5, 26, PROLEPTIC_MONTH, 2014 * 13 + 5 - 1},
                {2014, 5, 26, YEAR, 2014},
                {2014, 5, 26, ERA, 1},
                {1, 5, 8, ERA, 1},

                {2012, 9, 26, DAY_OF_WEEK, 5},
                {2012, 9, 26, DAY_OF_YEAR, 28 + 28 + 28 + 28 + 28 + 28 + 1 + 28 + 28 + 26},
                {2012, 9, 26, ALIGNED_DAY_OF_WEEK_IN_MONTH, 5},
                {2012, 9, 26, ALIGNED_WEEK_OF_MONTH, 4},
                {2014, 9, 26, ALIGNED_DAY_OF_WEEK_IN_YEAR, 5},
                {2012, 9, 26, ALIGNED_DAY_OF_WEEK_IN_YEAR, 5},
                {2012, 9, 28, ALIGNED_WEEK_OF_YEAR, 36},
                {2014, 9, 28, ALIGNED_WEEK_OF_YEAR, 36},

                {2014, 13, 29, DAY_OF_WEEK, 0},
                {2014, 13, 29, DAY_OF_MONTH, 29},
                {2014, 13, 29, DAY_OF_YEAR, 13 * 28 + 1},
                {2012, 13, 29, DAY_OF_YEAR, 13 * 28 + 1 + 1},
                {2014, 13, 29, ALIGNED_DAY_OF_WEEK_IN_MONTH, 0},
                {2014, 13, 29, ALIGNED_WEEK_OF_MONTH, 4},
                {2014, 13, 29, ALIGNED_DAY_OF_WEEK_IN_YEAR, 0},
                {2014, 13, 29, ALIGNED_WEEK_OF_YEAR, 52},
                {2014, 13, 29, MONTH_OF_YEAR, 13},
                {2014, 13, 29, PROLEPTIC_MONTH, 2014 * 13 + 13 - 1},

                {2012, 6, 28, DAY_OF_WEEK, 7},
                {2012, 6, 28, DAY_OF_MONTH, 28},
                {2012, 6, 28, DAY_OF_YEAR, 6 * 28},
                {2012, 6, 28, ALIGNED_DAY_OF_WEEK_IN_MONTH, 7},
                {2012, 6, 28, ALIGNED_WEEK_OF_MONTH, 4},
                {2012, 6, 28, ALIGNED_DAY_OF_WEEK_IN_YEAR, 7},
                {2012, 6, 28, ALIGNED_WEEK_OF_YEAR, 24},
                {2012, 6, 28, MONTH_OF_YEAR, 6},
                {2012, 6, 28, PROLEPTIC_MONTH, 2012 * 13 + 6 - 1},

                {2012, 6, 29, DAY_OF_WEEK, 0},
                {2012, 6, 29, DAY_OF_MONTH, 29},
                {2012, 6, 29, DAY_OF_YEAR, 6 * 28 + 1},
                {2012, 6, 29, ALIGNED_DAY_OF_WEEK_IN_MONTH, 0},
                {2012, 6, 29, ALIGNED_WEEK_OF_MONTH, 4},
                {2012, 6, 29, ALIGNED_DAY_OF_WEEK_IN_YEAR, 0},
                {2012, 6, 29, ALIGNED_WEEK_OF_YEAR, 24},
                {2012, 6, 29, MONTH_OF_YEAR, 6},
                {2012, 6, 29, PROLEPTIC_MONTH, 2012 * 13 + 6 - 1},

                {2012, 7, 1, DAY_OF_WEEK, 1},
                {2012, 7, 1, DAY_OF_MONTH, 1},
                {2012, 7, 1, DAY_OF_YEAR, 6 * 28 + 2},
                {2012, 7, 1, ALIGNED_DAY_OF_WEEK_IN_MONTH, 1},
                {2012, 7, 1, ALIGNED_WEEK_OF_MONTH, 1},
                {2012, 7, 1, ALIGNED_DAY_OF_WEEK_IN_YEAR, 1},
                {2012, 7, 1, ALIGNED_WEEK_OF_YEAR, 25},
                {2012, 7, 1, MONTH_OF_YEAR, 7},
                {2012, 7, 1, PROLEPTIC_MONTH, 2012 * 13 + 7 - 1},
        };
    }

    @ParameterizedTest
    @MethodSource("data_getLong")
    public void test_getLong(int year, int month, int dom, TemporalField field, long expected) {
        assertEquals(expected, ifc(year, month, dom).getLong(field));
    }

    @Test
    public void test_getLong_unsupported() {
        assertThrows(UnsupportedTemporalTypeException.class, () -> ifc(2012, 6, 28).getLong(MINUTE_OF_DAY));
    }

    //-----------------------------------------------------------------------
    // InternationalFixedDate.with
    //-----------------------------------------------------------------------
    public static Object[][] data_with() {
        return new Object[][] {
                {2014, 5, 26, DAY_OF_WEEK, 1, 2014, 5, 22},
                {2014, 5, 26, DAY_OF_WEEK, 5, 2014, 5, 26},
                {2014, 5, 26, DAY_OF_MONTH, 28, 2014, 5, 28},
                {2014, 5, 26, DAY_OF_MONTH, 26, 2014, 5, 26},
                {2014, 5, 26, DAY_OF_YEAR, 364, 2014, 13, 28},
                {2014, 5, 26, DAY_OF_YEAR, 138, 2014, 5, 26},
                {2014, 5, 26, ALIGNED_DAY_OF_WEEK_IN_MONTH, 3, 2014, 5, 24},
                {2014, 5, 26, ALIGNED_DAY_OF_WEEK_IN_MONTH, 5, 2014, 5, 26},
                {2014, 5, 26, ALIGNED_WEEK_OF_MONTH, 1, 2014, 5, 5},
                {2014, 5, 26, ALIGNED_WEEK_OF_MONTH, 4, 2014, 5, 26},
                {2014, 5, 26, ALIGNED_DAY_OF_WEEK_IN_YEAR, 2, 2014, 5, 23},
                {2014, 5, 26, ALIGNED_DAY_OF_WEEK_IN_YEAR, 5, 2014, 5, 26},
                {2014, 5, 26, ALIGNED_WEEK_OF_YEAR, 23, 2014, 6, 19},
                {2014, 5, 26, ALIGNED_WEEK_OF_YEAR, 20, 2014, 5, 26},
                {2014, 5, 26, MONTH_OF_YEAR, 4, 2014, 4, 26},
                {2014, 5, 26, MONTH_OF_YEAR, 5, 2014, 5, 26},
                {2014, 5, 26, PROLEPTIC_MONTH, 2013 * 13 + 3 - 1, 2013, 3, 26},
                {2014, 5, 26, PROLEPTIC_MONTH, 2014 * 13 + 5 - 1, 2014, 5, 26},
                {2014, 5, 26, YEAR, 2012, 2012, 5, 26},
                {2014, 5, 26, YEAR, 2014, 2014, 5, 26},
                {2014, 5, 26, YEAR_OF_ERA, 2012, 2012, 5, 26},
                {2014, 5, 26, YEAR_OF_ERA, 2014, 2014, 5, 26},
                {2014, 5, 26, ERA, 1, 2014, 5, 26},

                {2014, 13, 29, ALIGNED_DAY_OF_WEEK_IN_MONTH, 0, 2014, 13, 29},
                {2014, 13, 29, ALIGNED_DAY_OF_WEEK_IN_MONTH, 1, 2014, 13, 22},
                {2014, 13, 29, ALIGNED_DAY_OF_WEEK_IN_MONTH, 2, 2014, 13, 23},
                {2014, 13, 29, ALIGNED_DAY_OF_WEEK_IN_MONTH, 3, 2014, 13, 24},
                {2014, 13, 29, ALIGNED_DAY_OF_WEEK_IN_MONTH, 4, 2014, 13, 25},
                {2014, 13, 29, ALIGNED_DAY_OF_WEEK_IN_MONTH, 5, 2014, 13, 26},
                {2014, 13, 29, ALIGNED_DAY_OF_WEEK_IN_MONTH, 6, 2014, 13, 27},
                {2014, 13, 29, ALIGNED_DAY_OF_WEEK_IN_MONTH, 7, 2014, 13, 28},

                {2014, 13, 29, ALIGNED_DAY_OF_WEEK_IN_YEAR, 0, 2014, 13, 29},
                {2014, 13, 29, ALIGNED_DAY_OF_WEEK_IN_YEAR, 1, 2014, 13, 22},
                {2014, 13, 29, ALIGNED_DAY_OF_WEEK_IN_YEAR, 2, 2014, 13, 23},
                {2014, 13, 29, ALIGNED_DAY_OF_WEEK_IN_YEAR, 3, 2014, 13, 24},
                {2014, 13, 29, ALIGNED_DAY_OF_WEEK_IN_YEAR, 4, 2014, 13, 25},
                {2014, 13, 29, ALIGNED_DAY_OF_WEEK_IN_YEAR, 5, 2014, 13, 26},
                {2014, 13, 29, ALIGNED_DAY_OF_WEEK_IN_YEAR, 6, 2014, 13, 27},
                {2014, 13, 29, ALIGNED_DAY_OF_WEEK_IN_YEAR, 7, 2014, 13, 28},

                {2014, 13, 29, ALIGNED_WEEK_OF_MONTH, 4, 2014, 13, 29},
                {2014, 13, 29, ALIGNED_WEEK_OF_MONTH, 3, 2014, 13, 21},

                {2014, 13, 29, ALIGNED_WEEK_OF_YEAR, 52, 2014, 13, 29},
                {2014, 13, 29, ALIGNED_WEEK_OF_YEAR, 3, 2014, 1, 21},

                {2014, 13, 29, DAY_OF_WEEK, 0, 2014, 13, 29},
                {2014, 13, 28, DAY_OF_WEEK, 1, 2014, 13, 22},
                {2014, 13, 28, DAY_OF_WEEK, 2, 2014, 13, 23},
                {2014, 13, 28, DAY_OF_WEEK, 3, 2014, 13, 24},
                {2014, 13, 28, DAY_OF_WEEK, 4, 2014, 13, 25},
                {2014, 13, 28, DAY_OF_WEEK, 5, 2014, 13, 26},
                {2014, 13, 28, DAY_OF_WEEK, 6, 2014, 13, 27},
                {2014, 13, 28, DAY_OF_WEEK, 7, 2014, 13, 28},

                {2014, 13, 29, DAY_OF_MONTH, 1, 2014, 13, 1},
                {2014, 13, 29, DAY_OF_MONTH, 3, 2014, 13, 3},

                {2014, 13, 29, MONTH_OF_YEAR, 1, 2014, 1, 28},
                {2014, 13, 29, MONTH_OF_YEAR, 13, 2014, 13, 29},
                {2014, 13, 29, MONTH_OF_YEAR, 2, 2014, 2, 28},

                {2014, 13, 29, YEAR, 2014, 2014, 13, 29},
                {2014, 13, 29, YEAR, 2013, 2013, 13, 29},

                {2014, 3, 28, DAY_OF_MONTH, 1, 2014, 3, 1},
                {2014, 1, 28, DAY_OF_MONTH, 1, 2014, 1, 1},
                {2014, 3, 28, MONTH_OF_YEAR, 1, 2014, 1, 28},
                {2014, 3, 28, DAY_OF_YEAR, 365, 2014, 13, 29},
                {2012, 3, 28, DAY_OF_YEAR, 366, 2012, 13, 29},

                {2012, 6, 29, ALIGNED_DAY_OF_WEEK_IN_MONTH, 0, 2012, 6, 29},
                {2012, 6, 29, ALIGNED_DAY_OF_WEEK_IN_MONTH, 1, 2012, 6, 22},
                {2012, 6, 29, ALIGNED_DAY_OF_WEEK_IN_MONTH, 2, 2012, 6, 23},
                {2012, 6, 29, ALIGNED_DAY_OF_WEEK_IN_MONTH, 3, 2012, 6, 24},
                {2012, 6, 29, ALIGNED_DAY_OF_WEEK_IN_MONTH, 4, 2012, 6, 25},
                {2012, 6, 29, ALIGNED_DAY_OF_WEEK_IN_MONTH, 5, 2012, 6, 26},
                {2012, 6, 29, ALIGNED_DAY_OF_WEEK_IN_MONTH, 6, 2012, 6, 27},
                {2012, 6, 29, ALIGNED_DAY_OF_WEEK_IN_MONTH, 7, 2012, 6, 28},

                {2012, 6, 29, ALIGNED_DAY_OF_WEEK_IN_YEAR, 0, 2012, 6, 29},
                {2012, 6, 29, ALIGNED_DAY_OF_WEEK_IN_YEAR, 1, 2012, 6, 22},
                {2012, 6, 29, ALIGNED_DAY_OF_WEEK_IN_YEAR, 2, 2012, 6, 23},
                {2012, 6, 29, ALIGNED_DAY_OF_WEEK_IN_YEAR, 3, 2012, 6, 24},
                {2012, 6, 29, ALIGNED_DAY_OF_WEEK_IN_YEAR, 4, 2012, 6, 25},
                {2012, 6, 29, ALIGNED_DAY_OF_WEEK_IN_YEAR, 5, 2012, 6, 26},
                {2012, 6, 29, ALIGNED_DAY_OF_WEEK_IN_YEAR, 6, 2012, 6, 27},
                {2012, 6, 29, ALIGNED_DAY_OF_WEEK_IN_YEAR, 7, 2012, 6, 28},

                {2012, 6, 29, ALIGNED_WEEK_OF_MONTH, 4, 2012, 6, 29},
                {2012, 6, 29, ALIGNED_WEEK_OF_MONTH, 3, 2012, 6, 21},

                {2012, 6, 29, ALIGNED_WEEK_OF_YEAR, 24, 2012, 6, 29},
                {2012, 6, 29, ALIGNED_WEEK_OF_YEAR, 3, 2012, 1, 21},
                {2012, 1, 1, ALIGNED_WEEK_OF_YEAR, 52, 2012, 13, 22},
                {2012, 13, 28, ALIGNED_WEEK_OF_YEAR, 1, 2012, 1, 7},

                {2012, 6, 29, DAY_OF_WEEK, 0, 2012, 6, 29},
                {2012, 6, 29, DAY_OF_WEEK, 1, 2012, 6, 22},
                {2012, 6, 29, DAY_OF_WEEK, 2, 2012, 6, 23},
                {2012, 6, 29, DAY_OF_WEEK, 3, 2012, 6, 24},
                {2012, 6, 29, DAY_OF_WEEK, 4, 2012, 6, 25},
                {2012, 6, 29, DAY_OF_WEEK, 5, 2012, 6, 26},
                {2012, 6, 29, DAY_OF_WEEK, 6, 2012, 6, 27},
                {2012, 6, 29, DAY_OF_WEEK, 7, 2012, 6, 28},

                {2012, 6, 29, DAY_OF_MONTH, 1, 2012, 6, 1},
                {2012, 6, 29, DAY_OF_MONTH, 3, 2012, 6, 3},

                {2012, 6, 29, MONTH_OF_YEAR, 6, 2012, 6, 29},
                {2012, 6, 29, MONTH_OF_YEAR, 7, 2012, 7, 28},
                {2012, 6, 29, MONTH_OF_YEAR, 2, 2012, 2, 28},

                {2012, 6, 29, YEAR, 2012, 2012, 6, 29},
                {2012, 6, 29, YEAR, 2013, 2013, 6, 28},
                {2012, 6, 29, YEAR, 2011, 2011, 6, 28},
                {2012, 6, 29, YEAR, 2016, 2016, 6, 29},

                {2012, 6, 22, DAY_OF_MONTH, 29, 2012, 6, 29},

                {2012, 3, 28, DAY_OF_MONTH, 1, 2012, 3, 1},
                {2012, 1, 28, DAY_OF_MONTH, 1, 2012, 1, 1},
                {2012, 3, 28, MONTH_OF_YEAR, 1, 2012, 1, 28},
                {2012, 3, 28, DAY_OF_YEAR, 169, 2012, 6, 29},
                {2013, 3, 28, DAY_OF_YEAR, 169, 2013, 7, 1},
                {2013, 7, 1, YEAR, 2012, 2012, 7, 1},

                // lenient overflow
                {2013, 1, 1, DAY_OF_MONTH, 29, 2013, 2, 1},
                {2013, 6, 1, DAY_OF_MONTH, 29, 2013, 7, 1},
                {2012, 1, 1, DAY_OF_MONTH, 29, 2012, 2, 1},
                {2013, 1, 1, DAY_OF_YEAR, 366, 2014, 1, 1},
        };
    }

    @ParameterizedTest
    @MethodSource("data_with")
    public void test_with_TemporalField(int year, int month, int dom,
            TemporalField field, long value,
            int expectedYear, int expectedMonth, int expectedDom) {
        assertEquals(ifc(expectedYear, expectedMonth, expectedDom), ifc(year, month, dom).with(field, value));
    }

    public static Object[][] data_with_bad() {
        return new Object[][] {
                {2013, 1, 1, ALIGNED_DAY_OF_WEEK_IN_MONTH, 8},
                {2012, 1, 1, ALIGNED_DAY_OF_WEEK_IN_MONTH, 8},

                {2013, 1, 1, ALIGNED_DAY_OF_WEEK_IN_YEAR, 8},
                {2012, 1, 1, ALIGNED_DAY_OF_WEEK_IN_YEAR, 8},

                {2013, 1, 1, ALIGNED_WEEK_OF_MONTH, 0},
                {2013, 1, 1, ALIGNED_WEEK_OF_MONTH, 5},
                {2012, 1, 1, ALIGNED_WEEK_OF_MONTH, 0},
                {2012, 1, 1, ALIGNED_WEEK_OF_MONTH, 5},

                {2013, 1, 1, ALIGNED_WEEK_OF_YEAR, 0},
                {2013, 1, 1, ALIGNED_WEEK_OF_YEAR, 53},
                {2012, 1, 1, ALIGNED_WEEK_OF_YEAR, 0},
                {2012, 1, 1, ALIGNED_WEEK_OF_YEAR, 53},

                {2013, 1, 1, DAY_OF_WEEK, 8},
                {2012, 1, 1, DAY_OF_WEEK, 8},
                {2013, 1, 1, DAY_OF_MONTH, -1},
                {2012, 6, 1, DAY_OF_MONTH, 30},
                {2012, 1, 1, DAY_OF_MONTH, -2},
                {2013, 13, 1, DAY_OF_MONTH, 30},
                {2012, 13, 1, DAY_OF_MONTH, 30},

                {2013, 1, 1, DAY_OF_YEAR, 0},
                {2012, 1, 1, DAY_OF_YEAR, 0},
                {2012, 1, 1, DAY_OF_YEAR, 367},

                {2013, 1, 1, EPOCH_DAY, -719_163},
                {2013, 1, 1, EPOCH_DAY, 1_000_000 * 365L + 242_499 - 719_528 + 1},

                {2013, 1, 1, MONTH_OF_YEAR, -1},
                {2013, 1, 1, MONTH_OF_YEAR, 14},
                {2012, 1, 1, MONTH_OF_YEAR, -2},
                {2012, 1, 1, MONTH_OF_YEAR, 14},

                {2013, 1, 1, YEAR, 0},

                {2012, 6, 21, ALIGNED_WEEK_OF_MONTH, 0},
                {2012, 6, 21, ALIGNED_WEEK_OF_YEAR, 0},
        };
    }

    @ParameterizedTest
    @MethodSource("data_with_bad")
    public void test_with_TemporalField_badValue(int year, int month, int dom, TemporalField field, long value) {
        assertThrows(DateTimeException.class, () -> ifc(year, month, dom).with(field, value));
    }

    @Test
    public void test_with_TemporalField_unsupported() {
        assertThrows(UnsupportedTemporalTypeException.class, () -> ifc(2012, 6, 28).with(MINUTE_OF_DAY, 0));
    }

    //-----------------------------------------------------------------------
    // InternationalFixedDate.with(TemporalAdjuster)
    //-----------------------------------------------------------------------
    public static Object[][] data_temporalAdjusters_lastDayOfMonth() {
        return new Object[][] {
                {2012, 6, 23, 2012, 6, 29},
                {2012, 6, 29, 2012, 6, 29},
                {2009, 6, 23, 2009, 6, 28},
                {2007, 13, 23, 2007, 13, 29},
                {2005, 13, 29, 2005, 13, 29},
        };
    }

    @ParameterizedTest
    @MethodSource("data_temporalAdjusters_lastDayOfMonth")
    public void test_temporalAdjusters_LastDayOfMonth(int year, int month, int day, int expectedYear, int expectedMonth, int expectedDay) {
        InternationalFixedDate base = ifc(year, month, day);
        InternationalFixedDate expected = ifc(expectedYear, expectedMonth, expectedDay);
        InternationalFixedDate actual = base.with(TemporalAdjusters.lastDayOfMonth());
        assertEquals(expected, actual);
    }

    //-----------------------------------------------------------------------
    // InternationalFixedDate.with(Local*)
    //-----------------------------------------------------------------------
    @Test
    public void test_adjust_toLocalDate() {
        InternationalFixedDate fixed = ifc(2000, 1, 4);
        InternationalFixedDate test = fixed.with(LocalDate.of(2012, 7, 6));
        assertEquals(ifc(2012, 7, 19), test);
    }

    @Test
    public void test_adjust_toMonth() {
        InternationalFixedDate fixed = ifc(2000, 1, 4);
        assertThrows(DateTimeException.class, () -> fixed.with(Month.APRIL));
    }

    //-----------------------------------------------------------------------
    // LocalDate.with(InternationalFixedDate)
    //-----------------------------------------------------------------------
    @Test
    public void test_LocalDate_adjustToInternationalFixedDate() {
        InternationalFixedDate fixed = ifc(2012, 7, 19);
        LocalDate test = LocalDate.MIN.with(fixed);
        assertEquals(LocalDate.of(2012, 7, 6), test);
    }

    @Test
    public void test_LocalDateTime_adjustToInternationalFixedDate() {
        InternationalFixedDate fixed = ifc(2012, 7, 19);
        LocalDateTime test = LocalDateTime.MIN.with(fixed);
        assertEquals(LocalDateTime.of(2012, 7, 6, 0, 0), test);
    }

    //-----------------------------------------------------------------------
    // InternationalFixedDate.plus
    // InternationalFixedDate.minus
    //-----------------------------------------------------------------------
    public static Object[][] data_plus() {
        return new Object[][] {
                {2014, 5, 26, 0, DAYS, 2014, 5, 26},
                {2014, 5, 26, 8, DAYS, 2014, 6, 6},
                {2014, 5, 26, -3, DAYS, 2014, 5, 23},
                {2014, 5, 26, 0, WEEKS, 2014, 5, 26},
                {2014, 5, 26, 3, WEEKS, 2014, 6, 19},
                {2014, 5, 26, -5, WEEKS, 2014, 4, 19},
                {2014, 5, 26, 0, MONTHS, 2014, 5, 26},
                {2014, 5, 26, 3, MONTHS, 2014, 8, 26},
                {2014, 5, 26, -5, MONTHS, 2013, 13, 26},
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

                {2014, 13, 26, 3, WEEKS, 2015, 1, 19},
                {2014, 1, 26, -5, WEEKS, 2013, 13, 19},

                {2012, 6, 26, 3, WEEKS, 2012, 7, 19},
                {2012, 7, 26, -5, WEEKS, 2012, 6, 19},

                {2012, 6, 21, 52 + 1, WEEKS, 2013, 6, 28},
                {2013, 6, 21, 6 * 52 + 1, WEEKS, 2019, 6, 28},

                {2014, 1, 22, 1, WEEKS, 2014, 2, 1},
                {2014, 13, 22, 1, WEEKS, 2015, 1, 1},
                {2014, 13, 28, 1, WEEKS, 2015, 1, 7},
                {2014, 2, 3, 5, WEEKS, 2014, 3, 10},
        };
    }

    public static Object[][] data_plus_leap_and_year_day() {
        return new Object[][] {
                {2014, 13, 29, 0, DAYS, 2014, 13, 29},
                {2014, 13, 29, 8, DAYS, 2015, 1, 8},
                {2014, 13, 29, -3, DAYS, 2014, 13, 26},
                {2014, 13, 29, 0, WEEKS, 2014, 13, 29},
                {2014, 13, 29, 3, WEEKS, 2015, 1, 21},
                {2014, 13, 29, -5, WEEKS, 2014, 12, 21},
                {2014, 13, 29, 52, WEEKS, 2015, 13, 29},
                {2014, 13, 29, 0, MONTHS, 2014, 13, 29},
                {2014, 13, 29, 3, MONTHS, 2015, 3, 28},
                {2014, 13, 29, -5, MONTHS, 2014, 8, 28},
                {2014, 13, 29, 13, MONTHS, 2015, 13, 29},
                {2014, 13, 29, 0, YEARS, 2014, 13, 29},
                {2014, 13, 29, 3, YEARS, 2017, 13, 29},
                {2014, 13, 29, -5, YEARS, 2009, 13, 29},

                {2011, 13, 29, 4 * 6, WEEKS, 2012, 6, 29},
                {2012, 13, 29, 4 * -7, WEEKS, 2012, 6, 29},

                {2012, 6, 29, 0, DAYS, 2012, 6, 29},
                {2012, 6, 29, 8, DAYS, 2012, 7, 8},
                {2012, 6, 29, -3, DAYS, 2012, 6, 26},
                {2012, 6, 29, 0, WEEKS, 2012, 6, 29},
                {2012, 6, 29, 3, WEEKS, 2012, 7, 21},
                {2012, 6, 29, -5, WEEKS, 2012, 5, 21},
                {2012, 6, 29, 52 * 4, WEEKS, 2016, 6, 29},
                {2012, 6, 29, 0, MONTHS, 2012, 6, 29},
                {2012, 6, 29, 3, MONTHS, 2012, 9, 28},
                {2012, 6, 29, -5, MONTHS, 2012, 1, 28},
                {2012, 6, 29, 13 * 4, MONTHS, 2016, 6, 29},
                {2012, 6, 29, 0, YEARS, 2012, 6, 29},
                {2012, 6, 29, 3, YEARS, 2015, 6, 28},
                {2012, 6, 29, -5, YEARS, 2007, 6, 28},
                {2012, 6, 29, 4, YEARS, 2016, 6, 29},

                {2012, 6, 29, 4 * 7, WEEKS, 2012, 13, 29},
                {2012, 6, 29, 4 * -6, WEEKS, 2011, 13, 29},
        };
    }

    public static Object[][] data_minus_leap_and_year_day() {
        return new Object[][] {
                {2014, 13, 29, 0, DAYS, 2014, 13, 29},
                {2014, 13, 21, 8, DAYS, 2014, 13, 29},
                {2015, 1, 3, -3, DAYS, 2014, 13, 29},
                {2014, 13, 29, 0, WEEKS, 2014, 13, 29},
                {2014, 13, 7, 3, WEEKS, 2014, 13, 29},
                {2015, 2, 7, -5, WEEKS, 2014, 13, 29},
                {2013, 13, 29, 52, WEEKS, 2014, 13, 29},
                {2014, 13, 29, 0, MONTHS, 2014, 13, 29},
                {2014, 10, 28, 3, MONTHS, 2014, 13, 29},
                {2015, 5, 28, -5, MONTHS, 2014, 13, 29},
                {2013, 13, 29, 13, MONTHS, 2014, 13, 29},
                {2014, 13, 29, 0, YEARS, 2014, 13, 29},
                {2011, 13, 29, 3, YEARS, 2014, 13, 29},
                {2019, 13, 29, -5, YEARS, 2014, 13, 29},

                {2012, 6, 29, 4 * -6, WEEKS, 2011, 13, 29},
                {2012, 6, 29, 4 * 7, WEEKS, 2012, 13, 29},

                {2012, 6, 29, 0, DAYS, 2012, 6, 29},
                {2012, 6, 21, 8, DAYS, 2012, 6, 29},
                {2012, 7, 3, -3, DAYS, 2012, 6, 29},
                {2012, 6, 29, 0, WEEKS, 2012, 6, 29},
                {2012, 6, 7, 3, WEEKS, 2012, 6, 29},
                {2012, 8, 7, -5, WEEKS, 2012, 6, 29},
                {2012, 6, 29, 28, WEEKS, 2012, 13, 29},
                {2008, 6, 29, 52 * 4, WEEKS, 2012, 6, 29},
                {2012, 6, 29, 0, MONTHS, 2012, 6, 29},
                {2012, 3, 28, 3, MONTHS, 2012, 6, 29},
                {2012, 11, 28, -5, MONTHS, 2012, 6, 29},
                {2008, 6, 29, 13 * 4, MONTHS, 2012, 6, 29},
                {2012, 6, 29, 0, YEARS, 2012, 6, 29},
                {2009, 6, 28, 3, YEARS, 2012, 6, 29},
                {2017, 6, 28, -5, YEARS, 2012, 6, 29},
                {2008, 6, 29, 4, YEARS, 2012, 6, 29},

                {2012, 13, 29, 4 * -7, WEEKS, 2012, 6, 29},
                {2011, 13, 29, 4 * 6, WEEKS, 2012, 6, 29},
        };
    }

    @ParameterizedTest
    @MethodSource("data_plus")
    public void test_plus_TemporalUnit(int year, int month, int dom,
            long amount, TemporalUnit unit,
            int expectedYear, int expectedMonth, int expectedDom) {
        assertEquals(ifc(expectedYear, expectedMonth, expectedDom), ifc(year, month, dom).plus(amount, unit));
    }

    @ParameterizedTest
    @MethodSource("data_plus_leap_and_year_day")
    public void test_plus_leap_and_year_day_TemporalUnit(int year, int month, int dom,
            long amount, TemporalUnit unit,
            int expectedYear, int expectedMonth, int expectedDom) {
        assertEquals(ifc(expectedYear, expectedMonth, expectedDom), ifc(year, month, dom).plus(amount, unit));
    }

    @ParameterizedTest
    @MethodSource("data_plus")
    public void test_minus_TemporalUnit(
            int expectedYear, int expectedMonth, int expectedDom,
            long amount, TemporalUnit unit,
            int year, int month, int dom) {
        assertEquals(ifc(expectedYear, expectedMonth, expectedDom), ifc(year, month, dom).minus(amount, unit));
    }

    @ParameterizedTest
    @MethodSource("data_minus_leap_and_year_day")
    public void test_minus_leap_and_year_day_TemporalUnit(
            int expectedYear, int expectedMonth, int expectedDom,
            long amount, TemporalUnit unit,
            int year, int month, int dom) {
        assertEquals(ifc(expectedYear, expectedMonth, expectedDom), ifc(year, month, dom).minus(amount, unit));
    }

    @Test
    public void test_plus_MONTHS_overflowInt() {
        InternationalFixedDate date = ifc(222, 1, 1);
        assertThrows(DateTimeException.class, () -> date.plus(4294967296L + 5, MONTHS));
        assertThrows(DateTimeException.class, () -> date.plus(-4294967296L, MONTHS));
        assertThrows(DateTimeException.class, () -> date.plus(Long.MIN_VALUE + 1, MONTHS));
    }

    @Test
    public void test_plus_TemporalUnit_unsupported() {
        assertThrows(UnsupportedTemporalTypeException.class, () -> ifc(2012, 6, 28).plus(0, MINUTES));
    }

    //-----------------------------------------------------------------------
    // InternationalFixedDate.until
    //-----------------------------------------------------------------------
    public static Object[][] data_until() {
        return new Object[][] {
                {2014, 5, 26, 2014, 5, 26, DAYS, 0},
                {2014, 5, 26, 2014, 6, 4, DAYS, 6},
                {2014, 5, 26, 2014, 5, 20, DAYS, -6},
                {2014, 5, 26, 2014, 5, 26, WEEKS, 0},
                {2014, 5, 26, 2014, 6, 4, WEEKS, 0},
                {2014, 5, 26, 2014, 6, 5, WEEKS, 1},
                {2014, 5, 26, 2014, 5, 26, MONTHS, 0},
                {2014, 5, 26, 2014, 6, 25, MONTHS, 0},
                {2014, 5, 26, 2014, 6, 26, MONTHS, 1},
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
                {2014, 5, 26, 3014, 5, 26, ERAS, 0},

                {2014, 13, 28, 2015, 1, 1, DAYS, 2},
                {2014, 13, 28, 2014, 13, 29, DAYS, 1},
                {2014, 13, 29, 2015, 1, 1, DAYS, 1},
                {2015, 1, 1, 2014, 13, 24, DAYS, -6},
                {2014, 13, 29, 2014, 13, 29, WEEKS, 0},
                {2015, 1, 1, 2015, 1, 1, WEEKS, 0},
                {2015, 1, 1, 2014, 13, 28, WEEKS, 0},
                {2015, 1, 1, 2014, 13, 23, WEEKS, 0},
                {2015, 1, 1, 2014, 13, 22, WEEKS, -1},
                {2014, 13, 29, 2014, 13, 21, WEEKS, -1},
                {2014, 13, 29, 2014, 13, 22, WEEKS, 0},
                {2014, 13, 29, 2015, 1, 7, WEEKS, 0},
                {2014, 13, 29, 2015, 1, 8, WEEKS, 1},
                {2014, 13, 21, 2014, 13, 29, WEEKS, 1},
                {2014, 13, 22, 2014, 13, 29, WEEKS, 0},
                {2015, 1, 7, 2014, 13, 29, WEEKS, 0},
                {2015, 1, 8, 2014, 13, 29, WEEKS, -1},
                {2014, 13, 1, 2015, 1, 1, WEEKS, 4},
                {2014, 13, 29, 2014, 13, 29, MONTHS, 0},
                {2014, 13, 29, 2015, 1, 28, MONTHS, 0},
                {2014, 13, 29, 2015, 2, 1, MONTHS, 1},
                {2015, 2, 1, 2014, 13, 29, MONTHS, -1},
                {2015, 1, 28, 2014, 13, 29, MONTHS, 0},
                {2014, 12, 28, 2014, 13, 29, MONTHS, 1},
                {2014, 13, 1, 2014, 13, 29, MONTHS, 0},
                {2014, 13, 1, 2015, 1, 1, MONTHS, 1},
                {2014, 13, 29, 2014, 13, 29, YEARS, 0},
                {2014, 13, 29, 2015, 13, 28, YEARS, 0},
                {2014, 13, 29, 2015, 13, 29, YEARS, 1},
                {2014, 13, 29, 2016, 1, 1, YEARS, 1},
                {2014, 1, 1, 2014, 13, 29, YEARS, 0},
                {2013, 13, 29, 2014, 13, 29, YEARS, 1},
                {2013, 13, 28, 2014, 13, 29, YEARS, 1},

                {2012, 6, 28, 2012, 7, 1, DAYS, 2},
                {2012, 6, 28, 2012, 6, 29, DAYS, 1},
                {2012, 6, 29, 2012, 7, 1, DAYS, 1},
                {2012, 7, 1, 2012, 6, 24, DAYS, -6},
                {2012, 6, 29, 2012, 6, 29, WEEKS, 0},
                {2012, 7, 1, 2012, 7, 1, WEEKS, 0},
                {2012, 7, 1, 2012, 6, 28, WEEKS, 0},
                {2012, 7, 1, 2012, 6, 23, WEEKS, 0},
                {2012, 7, 1, 2012, 6, 22, WEEKS, -1},
                {2012, 6, 29, 2012, 6, 21, WEEKS, -1},
                {2012, 6, 29, 2012, 6, 22, WEEKS, 0},
                {2012, 6, 29, 2012, 7, 7, WEEKS, 0},
                {2012, 6, 29, 2012, 7, 8, WEEKS, 1},
                {2012, 6, 21, 2012, 6, 29, WEEKS, 1},
                {2012, 6, 22, 2012, 6, 29, WEEKS, 0},
                {2012, 7, 7, 2012, 6, 29, WEEKS, 0},
                {2012, 7, 8, 2012, 6, 29, WEEKS, -1},
                {2012, 6, 29, 2012, 6, 29, MONTHS, 0},
                {2012, 6, 29, 2012, 7, 28, MONTHS, 0},
                {2012, 6, 29, 2012, 8, 1, MONTHS, 1},
                {2012, 8, 1, 2012, 6, 29, MONTHS, -1},
                {2012, 7, 28, 2012, 6, 29, MONTHS, 0},
                {2012, 5, 28, 2012, 6, 29, MONTHS, 1},
                {2012, 6, 1, 2012, 6, 29, MONTHS, 0},
                {2012, 6, 1, 2012, 7, 1, MONTHS, 1},
                {2012, 6, 29, 2012, 6, 29, YEARS, 0},
                {2012, 6, 29, 2013, 6, 28, YEARS, 0},
                {2012, 6, 29, 2013, 7, 1, YEARS, 1},
                {2011, 7, 1, 2012, 6, 29, YEARS, 0},
                {2011, 6, 28, 2012, 6, 29, YEARS, 1},
                {2011, 7, 1, 2012, 7, 1, YEARS, 1},
                {2012, 6, 29, 2011, 6, 28, YEARS, -1},
                {2012, 6, 29, 2011, 7, 1, YEARS, 0},
                {2013, 7, 1, 2012, 6, 29, YEARS, -1},
                {2013, 6, 28, 2012, 6, 29, YEARS, 0},
                {2016, 6, 29, 2012, 6, 29, YEARS, -4},
                {2012, 6, 29, 2016, 6, 29, YEARS, 4},

                // The order is the 28th, Year Day, Leap Day, the 1st.
                // Year Day is "after the 28th"
                // Leap Day is "before the 1st"
                {2012, 6, 29, 2012, 13, 29, DAYS, 197},
                {2012, 6, 29, 2012, 13, 28, WEEKS, 27},
                {2012, 6, 29, 2012, 13, 29, WEEKS, 28},
                {2012, 6, 29, 2013, 1, 1, WEEKS, 28},
                {2012, 6, 29, 2011, 13, 28, WEEKS, -24},
                {2012, 6, 29, 2011, 13, 29, WEEKS, -24},
                {2012, 6, 29, 2012, 1, 1, WEEKS, -23},
                {2012, 13, 29, 2012, 6, 28, WEEKS, -28},
                {2012, 13, 29, 2012, 6, 29, WEEKS, -28},
                {2012, 13, 29, 2012, 7, 1, WEEKS, -27},
                {2011, 13, 29, 2012, 6, 28, WEEKS, 23},
                {2011, 13, 29, 2012, 6, 29, WEEKS, 24},
                {2011, 13, 29, 2012, 7, 1, WEEKS, 24},
                {2012, 13, 29, 2013, 13, 29, WEEKS, 52},
                {2012, 13, 29, 2016, 13, 29, WEEKS, 52 * 4},
                {2012, 6, 29, 2012, 13, 28, MONTHS, 6},
                {2012, 6, 29, 2012, 13, 29, MONTHS, 7},
                {2012, 6, 29, 2013, 1, 1, MONTHS, 7},
                {2012, 6, 29, 2011, 13, 28, MONTHS, -6},
                {2012, 6, 29, 2011, 13, 29, MONTHS, -6},
                {2012, 6, 29, 2012, 1, 1, MONTHS, -5},
                {2012, 6, 29, 2016, 6, 29, WEEKS, 52 * 4},
                {2012, 13, 29, 2012, 6, 28, MONTHS, -7},
                {2012, 13, 29, 2012, 6, 29, MONTHS, -7},
                {2012, 13, 29, 2012, 7, 1, MONTHS, -6},
                {2011, 13, 29, 2012, 6, 28, MONTHS, 5},
                {2011, 13, 29, 2012, 6, 29, MONTHS, 6},
                {2011, 13, 29, 2012, 7, 1, MONTHS, 6},
        };
    }

    public static Object[][] data_until_period() {
        return new Object[][] {
                {2014, 5, 26, 2014, 5, 26, 0, 0, 0},
                {2014, 5, 26, 2014, 6, 4, 0, 0, 6},
                {2014, 5, 26, 2014, 5, 20, 0, 0, -6},
                {2014, 5, 26, 2014, 6, 5, 0, 0, 7},
                {2014, 5, 26, 2014, 6, 25, 0, 0, 27},
                {2014, 5, 26, 2014, 6, 26, 0, 1, 0},
                {2014, 5, 26, 2015, 5, 25, 0, 12, 27},
                {2014, 5, 26, 2015, 5, 26, 1, 0, 0},
                {2014, 5, 26, 2024, 5, 25, 9, 12, 27},

                {2011, 13, 26, 2013, 13, 26, 2, 0, 0},
                {2011, 13, 26, 2012, 13, 26, 1, 0, 0},
                {2012, 13, 26, 2011, 13, 26, -1, 0, 0},
                {2012, 13, 26, 2013, 13, 26, 1, 0, 0},

                {2011, 13, 6, 2012, 13, 6, 1, 0, 0},
                {2012, 13, 6, 2011, 13, 6, -1, 0, 0},
                {2011, 13, 1, 2012, 13, 7, 1, 0, 6},
                {2012, 13, 7, 2011, 13, 1, -1, 0, -6},

                {2011, 12, 28, 2012, 13, 1, 1, 0, 1},
                {2012, 13, 1, 2011, 12, 28, -1, 0, -1},
                {2013, 13, 6, 2012, 13, 6, -1, 0, 0},
                {2012, 13, 6, 2013, 13, 6, 1, 0, 0},

                // start with Year Day
                {2012, 13, 29, 2012, 13, 29, 0, 0, 0},
                {2012, 13, 29, 2013, 13, 29, 1, 0, 0},
                {2011, 13, 29, 2010, 13, 29, -1, 0, 0},
                {2000, 13, 29, 2001, 13, 29, 1, 0, 0},
                {2007, 13, 29, 2008, 1, 1, 0, 0, 1},
                {2005, 13, 29, 2006, 2, 1, 0, 1, 1},
                {2003, 13, 29, 2004, 6, 29, 0, 6, 0},
                {2003, 13, 29, 2004, 7, 1, 0, 6, 1},
                {2004, 13, 29, 2004, 6, 29, 0, -7, 0},
                {2004, 13, 29, 2004, 7, 1, 0, -6, -27},
                {2003, 13, 29, 2005, 1, 1, 1, 0, 1},
                {2003, 13, 29, 2002, 13, 28, -1, 0, -1},

                // start with one day before Year Day
                {2003, 13, 28, 2004, 6, 29, 0, 6, 1},
                {2003, 13, 28, 2004, 7, 1, 0, 6, 2},
                {2004, 13, 28, 2004, 6, 29, 0, -6, -28},
                {2004, 13, 28, 2004, 7, 1, 0, -6, -27},
                {2003, 13, 28, 2005, 1, 1, 1, 0, 2},
                {2003, 13, 28, 2002, 13, 28, -1, 0, 0},
                {2007, 13, 28, 2008, 1, 1, 0, 0, 2},
                {2005, 13, 28, 2006, 2, 1, 0, 1, 1},

                // start with Leap Day
                {2008, 6, 29, 2008, 6, 29, 0, 0, 0},
                {2012, 6, 29, 2016, 6, 29, 4, 0, 0},
                {2024, 6, 29, 2020, 6, 29, -4, 0, 0},
                {2000, 6, 29, 2032, 6, 29, 32, 0, 0},
                {2024, 6, 29, 2000, 6, 29, -24, 0, 0},
                {2004, 6, 29, 2004, 13, 29, 0, 7, 0},
                {2004, 6, 29, 2004, 13, 28, 0, 6, 28}, // yes, 6 months and 28 days here, not 7 months flat
                {2004, 6, 29, 2003, 13, 29, 0, -6, 0},
                {2004, 6, 29, 2003, 13, 28, 0, -6, -1},
                {2004, 6, 29, 2003, 6, 28, -1, 0, 0},
                {2000, 6, 29, 2000, 7, 1, 0, 0, 1},
                {2000, 6, 29, 2000, 8, 1, 0, 1, 1},

                // start with one day before Leap Day
                {2004, 6, 28, 2004, 13, 29, 0, 7, 1},
                {2004, 6, 28, 2004, 13, 28, 0, 7, 0},
                {2004, 6, 28, 2003, 13, 29, 0, -5, -28}, // yes, -5 months and -28 days here, not -6 months flat
                {2004, 6, 28, 2003, 13, 28, 0, -6, 0},
                {2000, 6, 28, 2000, 7, 1, 0, 0, 2},
                {2000, 6, 28, 2000, 8, 1, 0, 1, 1},

                // across Year Day
                {2005, 1, 10, 2006, 1, 9, 0, 12, 28},
                {406, 10, 19, 591, 1, 18, 184, 3, 28},
                {2006, 1, 9, 2005, 1, 10, 0, -12, -27},
        };
    }

    @ParameterizedTest
    @MethodSource("data_until")
    public void test_until_TemporalUnit(
            int year1, int month1, int dom1,
            int year2, int month2, int dom2,
            TemporalUnit unit, long expected) {
        InternationalFixedDate start = ifc(year1, month1, dom1);
        InternationalFixedDate end = ifc(year2, month2, dom2);
        assertEquals(expected, start.until(end, unit));
    }

    @ParameterizedTest
    @MethodSource("data_until_period")
    public void test_until_end(
            int year1, int month1, int dom1,
            int year2, int month2, int dom2,
            int yearPeriod, int monthPeriod, int dayPeriod) {
        InternationalFixedDate start = ifc(year1, month1, dom1);
        InternationalFixedDate end = ifc(year2, month2, dom2);
        ChronoPeriod period = CHRONOLOGY.period(yearPeriod, monthPeriod, dayPeriod);
        assertEquals(period, start.until(end));
    }

    @Test
    public void test_until_TemporalUnit_unsupported() {
        InternationalFixedDate start = ifc(2012, 6, 28);
        InternationalFixedDate end = ifc(2012, 7, 1);
        assertThrows(UnsupportedTemporalTypeException.class, () -> start.until(end, MINUTES));
    }

    //-----------------------------------------------------------------------
    // InternationalFixedDate.period
    //-----------------------------------------------------------------------
    @Test
    public void test_plus_Period() {
        assertEquals(ifc(2014, 8, 1), ifc(2014, 5, 26).plus(CHRONOLOGY.period(0, 2, 3)));
    }

    @Test
    public void test_plus_Period_ISO() {
        assertThrows(DateTimeException.class, () -> ifc(2014, 5, 26).plus(Period.ofMonths(2)));
    }

    @Test
    public void test_minus_Period() {
        assertEquals(ifc(2014, 3, 23), ifc(2014, 5, 26).minus(CHRONOLOGY.period(0, 2, 3)));
    }

    @Test
    public void test_minus_Period_ISO() {
        assertThrows(DateTimeException.class, () -> ifc(2014, 5, 26).minus(Period.ofMonths(2)));
    }

    //-----------------------------------------------------------------------
    // until(), period and weeks
    //-----------------------------------------------------------------------
    private static void assertUntil(InternationalFixedDate start, InternationalFixedDate end, int years, int months, int days) {
        ChronoPeriod expected = CHRONOLOGY.period(years, months, days);
        assertEquals(expected, start.until(end), start + " -> " + end);
        assertEquals(end, start.plus(expected), start + " -> " + end);
    }

    @Test
    public void test_until_period_branches() {
        // same month
        assertUntil(ifc(2014, 1, 10), ifc(2014, 1, 20), 0, 0, 10);
        assertUntil(ifc(2014, 1, 20), ifc(2014, 1, 10), 0, 0, -10);
        // forward, end day >= start day
        assertUntil(ifc(2014, 1, 10), ifc(2014, 3, 20), 0, 2, 10);
        // forward, end day < start day, so one fewer month
        assertUntil(ifc(2014, 1, 20), ifc(2014, 3, 10), 0, 1, 18);
        // backward, end day < start day
        assertUntil(ifc(2014, 3, 20), ifc(2014, 1, 10), 0, -2, -10);
        // backward, end day == start day
        assertUntil(ifc(2014, 3, 20), ifc(2014, 2, 20), 0, -1, 0);
        // backward, end day > start day, so one fewer month
        assertUntil(ifc(2014, 3, 10), ifc(2014, 1, 20), 0, -1, -18);
        // across years
        assertUntil(ifc(2014, 1, 20), ifc(2016, 3, 10), 2, 1, 18);
        assertUntil(ifc(2016, 3, 10), ifc(2014, 1, 20), -2, -1, -18);
        // start day clamped when adding the months
        assertUntil(ifc(2014, 13, 29), ifc(2015, 5, 28), 0, 4, 28);
        assertUntil(ifc(2012, 6, 29), ifc(2012, 8, 28), 0, 1, 28);
        // Leap Day and Year Day are days, not weeks, so no special handling in the period
        assertUntil(ifc(2012, 6, 29), ifc(2012, 7, 7), 0, 0, 7);
        assertUntil(ifc(2014, 13, 29), ifc(2015, 1, 7), 0, 0, 7);
    }

    @Test
    public void test_until_periodRoundTrip_aroundSpecialDays() {
        for (int[] ym : new int[][] {{2012, 6}, {2012, 13}, {2013, 13}, {2011, 13}}) {
            for (int day = 20; day <= 29; day++) {
                InternationalFixedDate start = ifc(ym[0], ym[1], day);
                for (int i = 0; i < 800; i++) {
                    InternationalFixedDate forward = start.plus(i, DAYS);
                    assertEquals(forward, start.plus(start.until(forward)), start + " -> " + forward);
                    InternationalFixedDate backward = start.minus(i, DAYS);
                    assertEquals(backward, start.plus(start.until(backward)), start + " -> " + backward);
                }
            }
        }
    }

    @Test
    public void test_until_neverPassesEnd() {
        TemporalUnit[] units = {DAYS, WEEKS, MONTHS, YEARS, DECADES};
        for (int[] ym : new int[][] {{2012, 6}, {2012, 13}, {2013, 13}, {2013, 1}}) {
            for (int day = 1; day <= 29; day++) {
                if (day > CHRONOLOGY.date(ym[0], ym[1], 1).lengthOfMonth()) {
                    continue;
                }
                InternationalFixedDate start = ifc(ym[0], ym[1], day);
                for (int i = -1500; i < 1500; i += 7) {
                    InternationalFixedDate end = start.plus(i, DAYS);
                    for (TemporalUnit unit : units) {
                        long n = start.until(end, unit);
                        InternationalFixedDate result = start.plus(n, unit);
                        assertTrue(i >= 0 ? !result.isAfter(end) : !result.isBefore(end), start + " -> " + end + " " + unit);
                    }
                }
            }
        }
    }

    @Test
    public void test_until_weeks_consistent() {
        // week arithmetic keeps the day-of-week, Leap Day and Year Day are day-of-week 0 of the last week
        for (InternationalFixedDate start : new InternationalFixedDate[] {
                ifc(2012, 6, 29), ifc(2013, 13, 29),
                ifc(2012, 6, 22), ifc(2012, 6, 28),
                ifc(2012, 7, 1), ifc(2013, 1, 7)}) {
            for (int i = -600; i <= 600; i++) {
                InternationalFixedDate end = start.plus(i, DAYS);
                long weeks = start.until(end, WEEKS);
                InternationalFixedDate plusWeeks = start.plus(weeks, WEEKS);
                if (i >= 0) {
                    assertFalse(plusWeeks.isAfter(end), start + " -> " + end);
                } else {
                    assertFalse(plusWeeks.isBefore(end), start + " -> " + end);
                }
                // never off by more than a week (8 days at most)
                assertTrue(Math.abs(end.toEpochDay() - plusWeeks.toEpochDay()) <= 8, start + " -> " + end);
                assertEquals(start.minus(weeks, WEEKS), start.plus(-weeks, WEEKS));
            }
        }
    }

    @Test
    public void test_until_weeks_specialDays() {
        // see comment on weeksUntil() in InternationalFixedDate.java for the rationale of these assertions
        assertEquals(0, ifc(2014, 13, 29).until(ifc(2015, 1, 7), WEEKS));
        assertEquals(ifc(2015, 1, 7), ifc(2014, 13, 29).plus(1, WEEKS));
        assertEquals(1, ifc(2014, 13, 29).until(ifc(2015, 1, 8), WEEKS));
        assertEquals(7, ifc(2014, 13, 29).until(ifc(2015, 1, 7), DAYS));
        // week of the last day-of-week 0
        assertEquals(ifc(2012, 6, 29), ifc(2012, 6, 22).plus(0, WEEKS).with(DAY_OF_WEEK, 0));
        assertEquals(ifc(2012, 6, 29), ifc(2012, 5, 28).plus(0, WEEKS).plus(1, MONTHS).with(DAY_OF_WEEK, 0));
        assertEquals(ifc(2012, 7, 7), ifc(2012, 6, 29).plus(1, WEEKS));
        assertEquals(ifc(2012, 6, 14), ifc(2012, 6, 29).plus(-2, WEEKS));
    }

    //-----------------------------------------------------------------------
    // plus() and minus() edge cases
    //-----------------------------------------------------------------------
    @Test
    public void test_plus_clamped() {
        assertEquals(ifc(2015, 1, 28), ifc(2014, 13, 29).plus(1, MONTHS));
        assertEquals(ifc(2012, 7, 28), ifc(2012, 6, 29).plus(1, MONTHS));
        assertEquals(ifc(2012, 5, 28), ifc(2012, 6, 29).minus(1, MONTHS));
        assertEquals(ifc(2013, 6, 28), ifc(2012, 6, 29).plus(1, YEARS));
        assertEquals(ifc(2011, 6, 28), ifc(2012, 6, 29).minus(1, YEARS));
        assertEquals(ifc(2016, 6, 29), ifc(2012, 6, 29).plus(4, YEARS));
        assertEquals(ifc(2013, 13, 29), ifc(2012, 13, 29).plus(1, YEARS));
    }

    @Test
    public void test_minus_sameAsPlusNegative() {
        for (InternationalFixedDate base : new InternationalFixedDate[] {
                ifc(20012, 3, 28), ifc(20012, 6, 29), ifc(20012, 13, 29)}) {
            for (TemporalUnit unit : new TemporalUnit[] {DAYS, WEEKS, MONTHS, YEARS, DECADES, CENTURIES, MILLENNIA}) {
                for (long amount : new long[] {-13, -1, 0, 1, 13}) {
                    assertEquals(base.plus(-amount, unit), base.minus(amount, unit));
                }
            }
        }
    }

    @Test
    public void test_plus_outOfRange() {
        InternationalFixedDate min = ifc(1, 1, 1);
        InternationalFixedDate max = ifc(999_999, 13, 29);
        assertEquals(max, max.plus(0, DAYS));
        assertThrows(DateTimeException.class, () -> max.plus(1, DAYS));
        assertThrows(DateTimeException.class, () -> min.minus(1, DAYS));
        assertThrows(DateTimeException.class, () -> max.plus(1, WEEKS));
        assertThrows(DateTimeException.class, () -> min.minus(1, WEEKS));
        assertThrows(DateTimeException.class, () -> max.plus(1, MONTHS));
        assertThrows(DateTimeException.class, () -> min.minus(1, MONTHS));
        assertThrows(DateTimeException.class, () -> max.plus(1, YEARS));
        assertThrows(DateTimeException.class, () -> min.minus(1, YEARS));
        assertThrows(DateTimeException.class, () -> max.plus(1, DECADES));
        assertThrows(DateTimeException.class, () -> max.plus(1, CENTURIES));
        assertThrows(DateTimeException.class, () -> max.plus(1, MILLENNIA));
        assertThrows(DateTimeException.class, () -> max.plus(1, ERAS));
        assertThrows(DateTimeException.class, () -> min.minus(1, ERAS));
    }

    @Test
    public void test_plus_overflow() {
        InternationalFixedDate base = ifc(2012, 6, 28);
        assertThrows(RuntimeException.class, () -> base.plus(Long.MAX_VALUE, DAYS));
        assertThrows(RuntimeException.class, () -> base.plus(Long.MAX_VALUE, WEEKS));
        assertThrows(RuntimeException.class, () -> base.plus(Long.MAX_VALUE, MONTHS));
        assertThrows(RuntimeException.class, () -> base.plus(Long.MAX_VALUE, YEARS));
        assertThrows(RuntimeException.class, () -> base.plus(Long.MAX_VALUE, DECADES));
        assertThrows(RuntimeException.class, () -> base.plus(Long.MAX_VALUE, CENTURIES));
        assertThrows(RuntimeException.class, () -> base.plus(Long.MAX_VALUE, MILLENNIA));
        assertThrows(RuntimeException.class, () -> base.minus(Long.MIN_VALUE, DAYS));
        assertThrows(RuntimeException.class, () -> base.minus(Long.MIN_VALUE, WEEKS));
        assertThrows(RuntimeException.class, () -> base.minus(Long.MIN_VALUE, YEARS));
    }

    //-----------------------------------------------------------------------
    // with() and fields across all days
    //-----------------------------------------------------------------------
    private static final TemporalField[] ALL_FIELDS = {
            DAY_OF_WEEK, ALIGNED_DAY_OF_WEEK_IN_MONTH, ALIGNED_DAY_OF_WEEK_IN_YEAR, DAY_OF_MONTH, DAY_OF_YEAR,
            EPOCH_DAY, ALIGNED_WEEK_OF_MONTH, ALIGNED_WEEK_OF_YEAR, MONTH_OF_YEAR, PROLEPTIC_MONTH,
            YEAR_OF_ERA, YEAR, ERA};

    @Test
    public void test_fields_rangeAndWithRoundTrip() {
        InternationalFixedDate date = ifc(2011, 1, 1);
        for (int i = 0; i < 3 * 366; i++) {
            for (TemporalField field : ALL_FIELDS) {
                long value = date.getLong(field);
                assertTrue(date.range(field).isValidValue(value), date + " " + field + " " + value);
                assertTrue(CHRONOLOGY.range((java.time.temporal.ChronoField) field).isValidValue(value), date + " " + field);
                assertEquals(date, date.with(field, value), date + " " + field);
            }
            date = date.plus(1, DAYS);
        }
    }

    @Test
    public void test_fields_weeks() {
        InternationalFixedDate date = ifc(2011, 1, 1);
        for (int i = 0; i < 3 * 366; i++) {
            boolean special = date.getDayOfMonth() == 29;
            int week = special ? 4 : (date.getDayOfMonth() - 1) / 7 + 1;
            assertEquals(week, date.get(ALIGNED_WEEK_OF_MONTH), date.toString());
            assertEquals((date.getMonth() - 1) * 4 + week, date.get(ALIGNED_WEEK_OF_YEAR), date.toString());
            assertEquals(special ? 0 : (date.getDayOfMonth() - 1) % 7 + 1, date.get(DAY_OF_WEEK), date.toString());
            assertEquals(date.get(DAY_OF_WEEK), date.get(ALIGNED_DAY_OF_WEEK_IN_MONTH), date.toString());
            assertEquals(date.get(DAY_OF_WEEK), date.get(ALIGNED_DAY_OF_WEEK_IN_YEAR), date.toString());
            date = date.plus(1, DAYS);
        }
    }

    @Test
    public void test_with_TemporalField_weeksAndDayOfWeek() {
        InternationalFixedDate date = ifc(2011, 1, 1);
        for (int i = 0; i < 3 * 366; i++) {
            for (int dow = 1; dow <= 7; dow++) {
                InternationalFixedDate adjusted = date.with(DAY_OF_WEEK, dow);
                assertEquals(dow, adjusted.get(DAY_OF_WEEK));
                assertEquals(date.get(ALIGNED_WEEK_OF_MONTH), adjusted.get(ALIGNED_WEEK_OF_MONTH));
                assertEquals(date.getMonth(), adjusted.getMonth());
                assertEquals(adjusted, date.with(ALIGNED_DAY_OF_WEEK_IN_MONTH, dow));
                assertEquals(adjusted, date.with(ALIGNED_DAY_OF_WEEK_IN_YEAR, dow));
            }
            for (int week = 1; week <= 4; week++) {
                InternationalFixedDate adjusted = date.with(ALIGNED_WEEK_OF_MONTH, week);
                assertEquals(week, adjusted.get(ALIGNED_WEEK_OF_MONTH));
                assertEquals(date.getMonth(), adjusted.getMonth());
                // Leap Day and Year Day become the last day of the week outside the last week
                assertEquals(date.get(DAY_OF_WEEK) == 0 && week < 4 ? 7 : date.get(DAY_OF_WEEK), adjusted.get(DAY_OF_WEEK));
            }
            for (int week = 1; week <= 52; week++) {
                InternationalFixedDate adjusted = date.with(ALIGNED_WEEK_OF_YEAR, week);
                assertEquals(week, adjusted.get(ALIGNED_WEEK_OF_YEAR));
                assertEquals(date.getProlepticYear(), adjusted.getProlepticYear());
            }
            date = date.plus(1, DAYS);
        }
    }

    @Test
    public void test_with_TemporalField_dayOfWeekZero() {
        assertEquals(ifc(2012, 6, 29), ifc(2012, 6, 22).with(DAY_OF_WEEK, 0));
        assertEquals(ifc(2012, 6, 29), ifc(2012, 6, 28).with(DAY_OF_WEEK, 0));
        assertEquals(ifc(2013, 13, 29), ifc(2013, 13, 25).with(DAY_OF_WEEK, 0));
        assertEquals(ifc(2012, 6, 28), ifc(2012, 6, 29).with(DAY_OF_WEEK, 7));
        assertEquals(ifc(2012, 6, 22), ifc(2012, 6, 29).with(DAY_OF_WEEK, 1));
        // no such day in the week, overflows to the first day of the next week
        assertEquals(ifc(2012, 6, 22), ifc(2012, 6, 21).with(DAY_OF_WEEK, 0));
        assertEquals(ifc(2013, 7, 1), ifc(2013, 6, 28).with(DAY_OF_WEEK, 0));
        assertEquals(ifc(2012, 2, 1), ifc(2012, 1, 22).with(DAY_OF_WEEK, 0));
    }

    @Test
    public void test_with_TemporalField_dayOverflow() {
        assertEquals(ifc(2013, 2, 1), ifc(2013, 1, 20).with(DAY_OF_MONTH, 29));
        assertEquals(ifc(2013, 7, 1), ifc(2013, 6, 20).with(DAY_OF_MONTH, 29));
        assertEquals(ifc(2012, 6, 29), ifc(2012, 6, 20).with(DAY_OF_MONTH, 29));
        assertEquals(ifc(2014, 1, 1), ifc(2013, 6, 20).with(DAY_OF_YEAR, 366));
        assertEquals(ifc(2012, 13, 29), ifc(2012, 6, 20).with(DAY_OF_YEAR, 366));
        assertThrows(DateTimeException.class, () -> ifc(2012, 6, 20).with(DAY_OF_MONTH, 30));
        assertThrows(DateTimeException.class, () -> ifc(2012, 6, 20).with(DAY_OF_YEAR, 367));
    }

    @Test
    public void test_with_TemporalField_zeroOnSpecialDays() {
        for (InternationalFixedDate date : new InternationalFixedDate[] {
                ifc(2012, 6, 29), ifc(2013, 13, 29), ifc(2012, 13, 29)}) {
            for (TemporalField field : new TemporalField[] {
                    YEAR, YEAR_OF_ERA, MONTH_OF_YEAR, PROLEPTIC_MONTH, DAY_OF_MONTH, DAY_OF_YEAR,
                    ALIGNED_WEEK_OF_MONTH, ALIGNED_WEEK_OF_YEAR, ERA}) {
                assertThrows(DateTimeException.class, () -> date.with(field, 0), date + " " + field);
            }
            assertEquals(InternationalFixedDate.ofEpochDay(0), date.with(EPOCH_DAY, 0));
            assertEquals(date, date.with(DAY_OF_WEEK, 0));
            assertEquals(date, date.with(ALIGNED_DAY_OF_WEEK_IN_MONTH, 0));
            assertEquals(date, date.with(ALIGNED_DAY_OF_WEEK_IN_YEAR, 0));
        }
    }

    @Test
    public void test_with_TemporalField_yearKeepsSpecialDay() {
        assertEquals(ifc(2016, 6, 29), ifc(2012, 6, 29).with(YEAR, 2016));
        assertEquals(ifc(2013, 6, 28), ifc(2012, 6, 29).with(YEAR, 2013));
        assertEquals(ifc(2013, 13, 29), ifc(2012, 13, 29).with(YEAR, 2013));
        assertEquals(ifc(2012, 13, 29), ifc(2012, 6, 29).with(MONTH_OF_YEAR, 13));
        assertEquals(ifc(2012, 7, 28), ifc(2012, 6, 29).with(MONTH_OF_YEAR, 7));
    }

    //-----------------------------------------------------------------------
    // equals() / hashCode()
    //-----------------------------------------------------------------------
    @Test
    public void test_equals_and_hashCode() {
        new EqualsTester()
                .addEqualityGroup(ifc(2000, 1, 3), ifc(2000, 1, 3))
                .addEqualityGroup(ifc(2000, 1, 4), ifc(2000, 1, 4))
                .addEqualityGroup(ifc(2000, 2, 3), ifc(2000, 2, 3))
                .addEqualityGroup(ifc(2000, 6, 28), ifc(2000, 6, 28))
                .addEqualityGroup(ifc(2000, 6, 29), ifc(2000, 6, 29))
                .addEqualityGroup(ifc(2000, 13, 28), ifc(2000, 13, 28))
                .addEqualityGroup(ifc(2001, 1, 1), ifc(2001, 1, 1))
                .addEqualityGroup(ifc(2001, 13, 29), ifc(2001, 13, 29))
                .addEqualityGroup(ifc(2004, 6, 29), ifc(2004, 6, 29))
                .testEquals();
    }

    //-----------------------------------------------------------------------
    // toString()
    //-----------------------------------------------------------------------
    public static Object[][] data_toString() {
        return new Object[][] {
                {ifc(1, 1, 1), "Ifc CE 1/01/01"},
                {ifc(2012, 6, 23), "Ifc CE 2012/06/23"},

                {ifc(1, 13, 29), "Ifc CE 1/13/29"},
                {ifc(2012, 6, 29), "Ifc CE 2012/06/29"},
                {ifc(2012, 13, 29), "Ifc CE 2012/13/29"},
        };
    }

    @ParameterizedTest
    @MethodSource("data_toString")
    public void test_toString(InternationalFixedDate date, String expected) {
        assertEquals(expected, date.toString());
    }

    //-----------------------------------------------------------------------
    @Test
    public void test_range_limits() {
        assertEquals(InternationalFixedDate.MIN, InternationalFixedDate.of(1, 1, 1));
        assertEquals(InternationalFixedDate.MAX, InternationalFixedDate.of(999_999, 13, 29));
        RangeLimitAssertions.assertNarrowRangeLimits(InternationalFixedChronology.INSTANCE, InternationalFixedDate.MIN, InternationalFixedDate.MAX);
        assertThrows(DateTimeException.class, () -> InternationalFixedDate.ofYearDay(0, 1));
        assertThrows(DateTimeException.class, () -> InternationalFixedDate.ofYearDay(1_000_000, 1));
    }
}
