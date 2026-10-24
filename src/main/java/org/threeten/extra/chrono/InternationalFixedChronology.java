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
import static java.time.temporal.ChronoField.MONTH_OF_YEAR;
import static java.time.temporal.ChronoField.YEAR;
import static java.time.temporal.ChronoUnit.MONTHS;

import java.io.Serializable;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.chrono.AbstractChronology;
import java.time.chrono.ChronoLocalDateTime;
import java.time.chrono.ChronoZonedDateTime;
import java.time.chrono.Chronology;
import java.time.chrono.Era;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoField;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalField;
import java.time.temporal.ValueRange;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * The International Fixed calendar system.
 * <p>
 * This chronology defines the rules of the International Fixed calendar system.
 * It shares the leap year rule with the Gregorian calendar.
 * Dates are aligned such that {@code 0001-01-01 (Ifc)} is {@code 0001-01-01 (ISO)}.
 * <p>
 * This class is not proleptic. It implements only years greater or equal to 1.
 * January 1st is the start of the year.
 * <p>
 * The fields are defined as follows:
 * <ul>
 * <li>era - There is only one era, the current 'Common Era' (CE).
 * <li>year-of-era - The year-of-era for the current era increases uniformly from the epoch at year 1.
 * <li>proleptic-year - The proleptic year is the same as the year-of-era for the current era.
 * <li>month-of-year - There are 13 months in an International Fixed year, numbered from 1 to 13.
 *  The extra month is 'Sol', which is inserted between June and July, but this class does not refer to month names directly.
 * <li>day-of-month - There are 28 days in a standard International Fixed month, numbered from 1 to 28,
 *  with day 29 used in months 6 and 13 (month 6 only has 29 days in a leap year).
 * <li>day-of-year - There are 365 days in a standard International Fixed year and 366 days in a leap year.
 *  The days are numbered accordingly.
 * <li>leap-year - Leap years occur every 4 years, but skips 3 out of four centuries, i.e. when the century
 *  is not divisible by 400. This is the same rule in use for the Gregorian calendar.
 * <li>day-of-week - every month starts on a Sunday and has 4 complete weeks, so the day-of-week is always 1-7 for days 1-28.
 *  Note that this means 1 is Sunday, unlike the ISO calendar where 1 is Monday.
 *  The intercalary days (Leap-Day and Year-Day) are considered to be day 0 of the last week of the month.
 *  Thus, the last week of the month with Year-Day and Leap-Day has 8 days, numbered 1 to 7 followed by 0.
 * </ul>
 *
 * <h3>Valid range</h3>
 * The supported range is {@code 1-01-01 (Ifc)} to {@code +999,999-13-29 (Ifc)}.
 * This corresponds to the ISO dates {@code 0001-01-01 (ISO)} to {@code +999999-12-31 (ISO)}.
 * Attempting to create or calculate a date outside this range throws {@code DateTimeException}.
 *
 * <h3>Implementation Requirements</h3>
 * This class is immutable and thread-safe.
 */
public final class InternationalFixedChronology extends AbstractChronology implements Serializable {

    /**
     * Singleton instance for the International fixed chronology.
     */
    public static final InternationalFixedChronology INSTANCE = new InternationalFixedChronology();
    /**
     * Serialization version.
     */
    private static final long serialVersionUID = -8252657100538813526L;
    /**
     * Standard 7-day week.
     */
    static final int DAYS_IN_WEEK = 7;
    /**
     * There are 28 days in a standard month.
     */
    static final int DAYS_IN_MONTH = 28;
    /**
     * There are 29 days in a long month.
     */
    static final int DAYS_IN_MONTH_LONG = 29;
    /**
     * There are 13 months of 28 days plus Year-Day, so 365 days in a (non-leap) year.
     */
    static final int DAYS_IN_YEAR = 365;
    /**
     * In all months, there are 4 complete weeks.
     */
    static final int WEEKS_IN_MONTH = 4;
    /**
     * There are 52 weeks in a year.
     */
    private static final int WEEKS_IN_YEAR = 52;
    /**
     * There are 13 months in a year.
     */
    static final int MONTHS_IN_YEAR = 13;
    /**
     * The number of days in a 400-year cycle.
     */
    static final int DAYS_PER_CYCLE = 146097;
    /**
     * The number of days from year zero to year 1970, still the era only allows year 1 and higher.
     * There are five 400 year cycles from year zero to 2000.
     * There are 7 leap years from 1970 to 2000.
     */
    static final long DAYS_0000_TO_1970 = (DAYS_PER_CYCLE * 5L) - (30L * 365L + 7L);
    /**
     * Fields that are resolved separately from the inherited resolver.
     */
    private static final ChronoField[] WEEK_FIELDS = {
            ALIGNED_WEEK_OF_MONTH,
            ALIGNED_WEEK_OF_YEAR,
            ALIGNED_DAY_OF_WEEK_IN_MONTH,
            ALIGNED_DAY_OF_WEEK_IN_YEAR,
            DAY_OF_WEEK
    };
    static final ValueRange YEAR_RANGE = ValueRange.of(1, 999_999L);
    /**
     * Epoch day range.
     */
    static final ValueRange EPOCH_DAY_RANGE = ValueRange.of(-719_162, 364_522_971);
    /**
     * Range of proleptic month.
     */
    private static final ValueRange PROLEPTIC_MONTH_RANGE = ValueRange.of(13, 999_999 * 13L + 12);
    /**
     * Range of day of month.
     */
    static final ValueRange DAY_OF_MONTH_RANGE = ValueRange.of(1, DAYS_IN_MONTH, DAYS_IN_MONTH_LONG);
    /**
     * Range of week of month.
     */
    static final ValueRange WEEK_OF_MONTH_RANGE = ValueRange.of(1, WEEKS_IN_MONTH);
    /**
     * Range of week of year.
     */
    static final ValueRange WEEK_OF_YEAR_RANGE = ValueRange.of(1, WEEKS_IN_YEAR);
    /**
     * Range of month of year.
     */
    static final ValueRange MONTH_OF_YEAR_RANGE = ValueRange.of(1, MONTHS_IN_YEAR);
    /**
     * Range of eras.
     */
    private static final ValueRange ERA_RANGE = ValueRange.of(1, 1);

    /**
     * Private constructor, that is public to satisfy the {@code ServiceLoader}.
     * @deprecated Use the singleton {@link #INSTANCE} instead.
     */
    @Deprecated
    public InternationalFixedChronology() {
    }

    /**
     * Resolve singleton.
     *
     * @return the singleton instance, not null
     */
    @SuppressWarnings("static-method")
    private Object readResolve() {
        return INSTANCE;
    }

    //-----------------------------------------------------------------------
    /**
     * Gets the ID of the chronology - 'Ifc'.
     * <p>
     * The ID uniquely identifies the {@code Chronology}.
     * It can be used to lookup the {@code Chronology} using {@link Chronology#of(String)}.
     *
     * @return the chronology ID - 'Ifc'
     * @see #getCalendarType()
     */
    @Override
    public String getId() {
        return "Ifc";
    }

    /**
     * Gets the calendar type of the underlying calendar system, which returns null.
     * <p>
     * The <em>Unicode Locale Data Markup Language (LDML)</em> specification
     * does not define an identifier for this calendar system, thus null is returned.
     *
     * @return the calendar system type, null
     * @see #getId()
     */
    @Override
    public @Nullable String getCalendarType() {
        return null;
    }

    //-----------------------------------------------------------------------
    /**
     * Obtains a local date in International Fixed calendar system from the
     * era, year-of-era, month-of-year and day-of-month fields.
     *
     * @param era  the International Fixed era, not null
     * @param yearOfEra  the year-of-era
     * @param month  the month-of-year, from 1 to 13
     * @param dayOfMonth  the day-of-month, from 1 to 28, or 29 for Year-Day or Leap-Day
     * @return the International Fixed local date, not null
     * @throws DateTimeException if unable to create the date
     * @throws ClassCastException if the {@code era} is not a {@code InternationalFixedEra}
     */
    @Override
    public InternationalFixedDate date(Era era, int yearOfEra, int month, int dayOfMonth) {
        return date(prolepticYear(era, yearOfEra), month, dayOfMonth);
    }

    /**
     * Obtains a local date in International Fixed calendar system from the
     * proleptic-year, month-of-year and day-of-month fields.
     *
     * @param prolepticYear  the proleptic-year
     * @param month  the month-of-year, from 1 to 13
     * @param dayOfMonth  the day-of-month, from 1 to 28, or 29 for Year-Day or Leap-Day
     * @return the International Fixed local date, not null
     * @throws DateTimeException if unable to create the date
     */
    @Override
    public InternationalFixedDate date(int prolepticYear, int month, int dayOfMonth) {
        return InternationalFixedDate.of(prolepticYear, month, dayOfMonth);
    }

    /**
     * Obtains a local date in International Fixed calendar system from the
     * era, year-of-era and day-of-year fields.
     *
     * @param era  the International Fixed era, not null
     * @param yearOfEra  the year-of-era
     * @param dayOfYear  the day-of-year, from 1 to 365, or 366 in a leap year
     * @return the International Fixed local date, not null
     * @throws DateTimeException if unable to create the date
     * @throws ClassCastException if the {@code era} is not a {@code InternationalFixedEra}
     */
    @Override
    public InternationalFixedDate dateYearDay(Era era, int yearOfEra, int dayOfYear) {
        return dateYearDay(prolepticYear(era, yearOfEra), dayOfYear);
    }

    /**
     * Obtains a local date in International Fixed calendar system from the
     * proleptic-year and day-of-year fields.
     *
     * @param prolepticYear  the proleptic-year
     * @param dayOfYear  the day-of-year, from 1 to 365, or 366 in a leap year
     * @return the International Fixed local date, not null
     * @throws DateTimeException if unable to create the date
     */
    @Override
    public InternationalFixedDate dateYearDay(int prolepticYear, int dayOfYear) {
        return InternationalFixedDate.ofYearDay(prolepticYear, dayOfYear);
    }

    /**
     * Obtains a local date in the International Fixed calendar system from the epoch-day.
     *
     * @param epochDay  the epoch day
     * @return the International Fixed local date, not null
     * @throws DateTimeException if unable to create the date
     */
    @Override  // override with covariant return type
    public InternationalFixedDate dateEpochDay(long epochDay) {
        return InternationalFixedDate.ofEpochDay(epochDay);
    }

    //-------------------------------------------------------------------------
    /**
     * Obtains the current International Fixed local date from the system clock in the default time-zone.
     * <p>
     * This will query the {@link Clock#systemDefaultZone() system clock} in the default
     * time-zone to obtain the current date.
     * <p>
     * Using this method will prevent the ability to use an alternate clock for testing
     * because the clock is hard-coded.
     *
     * @return the current International Fixed local date using the system clock and default time-zone, not null
     * @throws DateTimeException if unable to create the date
     */
    @Override  // override with covariant return type
    public InternationalFixedDate dateNow() {
        return InternationalFixedDate.now();
    }

    /**
     * Obtains the current International Fixed local date from the system clock in the specified time-zone.
     * <p>
     * This will query the {@link Clock#system(ZoneId) system clock} to obtain the current date.
     * Specifying the time-zone avoids dependence on the default time-zone.
     * <p>
     * Using this method will prevent the ability to use an alternate clock for testing
     * because the clock is hard-coded.
     *
     * @param zone  the zone ID to use, not null
     * @return the current International Fixed local date using the system clock, not null
     * @throws DateTimeException if unable to create the date
     */
    @Override  // override with covariant return type
    public InternationalFixedDate dateNow(ZoneId zone) {
        return InternationalFixedDate.now(zone);
    }

    /**
     * Obtains the current International Fixed local date from the specified clock.
     * <p>
     * This will query the specified clock to obtain the current date - today.
     * Using this method allows the use of an alternate clock for testing.
     * The alternate clock may be introduced using {@link Clock dependency injection}.
     *
     * @param clock  the clock to use, not null
     * @return the current International Fixed local date, not null
     * @throws DateTimeException if unable to create the date
     */
    @Override  // override with covariant return type
    public InternationalFixedDate dateNow(Clock clock) {
        return InternationalFixedDate.now(clock);
    }

    //-------------------------------------------------------------------------
    /**
     * Obtains an International Fixed local date from another date-time object.
     *
     * @param temporal  the date-time object to convert, not null
     * @return the International Fixed local date, not null
     * @throws DateTimeException if unable to create the date
     */
    @Override
    public InternationalFixedDate date(TemporalAccessor temporal) {
        return InternationalFixedDate.from(temporal);
    }

    /**
     * Obtains an International Fixed local date-time from another date-time object.
     *
     * @param temporal  the date-time object to convert, not null
     * @return the International Fixed local date-time, not null
     * @throws DateTimeException if unable to create the date-time
     */
    @Override
    @SuppressWarnings("unchecked")
    public ChronoLocalDateTime<InternationalFixedDate> localDateTime(TemporalAccessor temporal) {
        return (ChronoLocalDateTime<InternationalFixedDate>) super.localDateTime(temporal);
    }

    /**
     * Obtains an International Fixed zoned date-time from another date-time object.
     *
     * @param temporal  the date-time object to convert, not null
     * @return the International Fixed zoned date-time, not null
     * @throws DateTimeException if unable to create the date-time
     */
    @Override
    @SuppressWarnings("unchecked")
    public ChronoZonedDateTime<InternationalFixedDate> zonedDateTime(TemporalAccessor temporal) {
        return (ChronoZonedDateTime<InternationalFixedDate>) super.zonedDateTime(temporal);
    }

    /**
     * Obtains an International Fixed zoned date-time in this chronology from an {@code Instant}.
     *
     * @param instant  the instant to create the date-time from, not null
     * @param zone  the time-zone, not null
     * @return the International Fixed zoned date-time, not null
     * @throws DateTimeException if the result exceeds the supported range
     */
    @Override
    @SuppressWarnings("unchecked")
    public ChronoZonedDateTime<InternationalFixedDate> zonedDateTime(Instant instant, ZoneId zone) {
        return (ChronoZonedDateTime<InternationalFixedDate>) super.zonedDateTime(instant, zone);
    }

    //-----------------------------------------------------------------------
    /**
     * Checks if the specified year is a leap year.
     * <p>
     * A leap-year is a year of a longer length than normal.
     * Leap years in the calendar system match those of the ISO calendar system.
     *
     * @param year  the proleptic-year to check, not validated for range
     * @return true if the year is a leap year
     */
    @Override
    public boolean isLeapYear(long year) {
        return ((year & 3) == 0) && ((year % 100) != 0 || (year % 400) == 0);
    }

    //-----------------------------------------------------------------------
    /**
     * Creates the chronology era object from the numeric value.
     * <p>
     * Only one era is supported, CE, with the value 1.
     *
     * @param eraValue  the era value
     * @return the calendar system era, not null
     * @throws DateTimeException if unable to create the era
     */
    @Override
    public InternationalFixedEra eraOf(int eraValue) {
        return InternationalFixedEra.of(eraValue);
    }

    /**
     * Gets the list of eras for the chronology.
     * <p>
     * Only one era is supported, CE, with the value 1.
     *
     * @return the list of eras for the chronology, may be immutable, not null
     */
    @Override
    public List<Era> eras() {
        return Arrays.asList(InternationalFixedEra.values());
    }

    //-----------------------------------------------------------------------
    @Override
    public ValueRange range(ChronoField field) {
        switch (field) {
            case DAY_OF_WEEK:
            case ALIGNED_DAY_OF_WEEK_IN_MONTH:
            case ALIGNED_DAY_OF_WEEK_IN_YEAR:
                return ValueRange.of(0, 1, DAYS_IN_WEEK, DAYS_IN_WEEK);
            case DAY_OF_MONTH:
                return DAY_OF_MONTH_RANGE;
            case EPOCH_DAY:
                return EPOCH_DAY_RANGE;
            case ALIGNED_WEEK_OF_MONTH:
                return WEEK_OF_MONTH_RANGE;
            case ALIGNED_WEEK_OF_YEAR:
                return WEEK_OF_YEAR_RANGE;
            case MONTH_OF_YEAR:
                return MONTH_OF_YEAR_RANGE;
            case PROLEPTIC_MONTH:
                return PROLEPTIC_MONTH_RANGE;
            case YEAR_OF_ERA:
            case YEAR:
                return YEAR_RANGE;
            case ERA:
                return ERA_RANGE;
            default:
                return field.range();
        }
    }

    //-----------------------------------------------------------------------
    @Override
    public @Nullable InternationalFixedDate resolveDate(Map<TemporalField, Long> fieldValues, ResolverStyle resolverStyle) {
        // The inherited resolver handles epoch-day, proleptic-month, year-of-era, era and other common fields.
        // The week fields are withheld from it, as the inherited aligned-week handling is wrong for this calendar,
        // and are resolved here if the inherited resolver could not produce a date.
        Map<TemporalField, Long> weekValues = new HashMap<>();
        for (ChronoField field : WEEK_FIELDS) {
            Long value = fieldValues.remove(field);
            if (value != null) {
                weekValues.put(field, value);
            }
        }
        InternationalFixedDate date = (InternationalFixedDate) super.resolveDate(fieldValues, resolverStyle);
        fieldValues.putAll(weekValues);
        if (date != null) {
            return date;
        }
        return resolveWeekFields(fieldValues, resolverStyle);
    }

    // The inherited resolution treats aligned weeks and days as plain day offsets, which cannot reach Leap Day or
    // Year Day (day-of-week 0), is wrong after Leap Day in the year form, and in lenient mode is one day early for DAY_OF_WEEK.
    // Instead, the weeks are added to the first day of the month/year and then the day-of-week is set,
    // so that STRICT rejects day-of-week 0 in a short week, while SMART and LENIENT overflow to the next week, as with().
    private @Nullable InternationalFixedDate resolveWeekFields(Map<TemporalField, Long> fieldValues, ResolverStyle resolverStyle) {
        // YEAR_OF_ERA and ERA are handled by the inherited resolver, so YEAR can be used directly here
        // the month form is only chosen if a compatible weekday is present, otherwise the year form is tried,
        // leaving the month fields in the map for cross-checking
        boolean monthForm = fieldValues.containsKey(ALIGNED_WEEK_OF_MONTH) && fieldValues.containsKey(MONTH_OF_YEAR) &&
                (fieldValues.containsKey(ALIGNED_DAY_OF_WEEK_IN_MONTH) || fieldValues.containsKey(DAY_OF_WEEK));
        ChronoField weekField = monthForm ? ALIGNED_WEEK_OF_MONTH : ALIGNED_WEEK_OF_YEAR;
        ChronoField alignedDow = monthForm ? ALIGNED_DAY_OF_WEEK_IN_MONTH : ALIGNED_DAY_OF_WEEK_IN_YEAR;
        ChronoField dowField = fieldValues.containsKey(alignedDow) ? alignedDow : DAY_OF_WEEK;
        Long year = fieldValues.get(YEAR);
        Long week = fieldValues.get(weekField);
        Long dow = fieldValues.get(dowField);
        if (year == null || week == null || dow == null || fieldValues.containsKey(monthForm ? DAY_OF_MONTH : DAY_OF_YEAR)) {
            return null;
        }
        // set month=1 to unify ALIGNED_DAY_OF_WEEK_IN_MONTH and ALIGNED_DAY_OF_WEEK_IN_YEAR
        long month = monthForm ? fieldValues.get(MONTH_OF_YEAR) : 1;
        int y = YEAR_RANGE.checkValidIntValue(year, YEAR);
        boolean lenient = resolverStyle == ResolverStyle.LENIENT;
        if (!lenient) {
            MONTH_OF_YEAR_RANGE.checkValidValue(month, MONTH_OF_YEAR);
            range(weekField).checkValidValue(week, weekField);
            range(dowField).checkValidValue(dow, dowField);
        }
        // determine the base date, which is the Jan 1st, plus the relative months and relative weeks
        long weeks = Math.subtractExact(week, 1);
        InternationalFixedDate base = date(y, 1, 1).plus(Math.subtractExact(month, 1), MONTHS).plusWeeks(weeks);
        // strict: reject day-of-week 0 in a short week
        // smart: treat day-of-week 0 as day 8 (which overflows to the next week if the week is short)
        // lenient: treat day-of-week 0 as day 8 in long weeks, but as day 0 in short weeks
        long dayOfWeek = dow;
        if (dayOfWeek == 0) {
            boolean leapWeek = base.isLeapWeek();
            if (resolverStyle == ResolverStyle.STRICT && !leapWeek) {
                throw new DateTimeException("Strict mode rejected day-of-week 0 in week " + week
                        + (monthForm ? " of month " + month + " of year " : " of year ") + y);
            }
            if (leapWeek || !lenient) {
                dayOfWeek = 8;
            }
        }
        InternationalFixedDate result = (InternationalFixedDate) base.plusDays(Math.subtractExact(dayOfWeek, 1));
        fieldValues.remove(YEAR);
        if (monthForm) {
            fieldValues.remove(MONTH_OF_YEAR);
        }
        fieldValues.remove(weekField);
        fieldValues.remove(dowField);
        return result;
    }

    @Override
    public int prolepticYear(Era era, int yearOfEra) {
        if (!(era instanceof InternationalFixedEra)) {
            throw new ClassCastException("Invalid era: " + era);
        }
        return YEAR_RANGE.checkValidIntValue(yearOfEra, ChronoField.YEAR_OF_ERA);
    }

    /**
     * Get the count of leap years since International fixed year 1.
     *
     * @param prolepticYear The year.
     * @return The number of leap years since International fixed year 1.
     */
    static long getLeapYearsBefore(long prolepticYear) {
        long yearBefore = prolepticYear - 1;
        return (yearBefore / 4) - (yearBefore / 100) + (yearBefore / 400);
    }
}
