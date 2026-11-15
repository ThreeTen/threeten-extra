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
 * The Discordian calendar system.
 * <p>
 * This chronology defines the rules of the Discordian calendar system.
 * The Discordian differs from the Gregorian in terms of month and week lengths, with an offset year.
 * Dates are aligned such that each Discordian year starts with each ISO year, with an offset index.
 * <p>
 * This class is not proleptic. It implements Discordian rules only since YOLD 1 (ISO BCE 1166).
 * <p>
 * The fields are defined as follows:
 * <ul>
 * <li>era - There is one era, the current 'Year of Our Lady of Discord' (YOLD).
 * <li>year-of-era - The year-of-era for the current era increases uniformly from the epoch at year one.
 * <li>proleptic-year - The proleptic year is the same as the year-of-era for the current era.
 * <li>month-of-year - There are 5 months in a Discordian year, numbered from 1 to 5.
 * <li>day-of-week - There are 5 days in a Discordian week, numbered from 1 to 5.
 *  Each year has exactly 73 weeks, with the first week starting on the first day of the year.
 *  Months are not aligned to weeks, as 73 days is not a multiple of 5.
 * <li>day-of-month - There are 73 days in each Discordian month, numbered from 1 to 73.
 * <li>day-of-year - There are 365 days in a standard Discordian year and 366 in a leap year.
 *  The days are numbered from 1 to 365 or 1 to 366.
 * <li>leap-year - Leap years occur in sync with ISO leap-years; that is, they occur every 4 ISO years,
 *  excepting when that ISO year is divisible by 100 but not 400.
 * <li>St. Tib's Day - St. Tib's Day occurs each leap-year, and is inserted between the 59th and 60th day of the
 *  first month, which means it is aligned with the ISO calendar leap-day (February 29th).
 *  For St. Tib's Day, month-of-year, day-of-month, day-of-week, aligned-week-of-year,
 *  aligned-week-of-month and aligned-day-of-week-in-month/year all return 0.
 *  These fields are defined to have a range of (0, 0) on St. Tib's Day, and (1, n) on every other date.
 *  By contrast, day-of-year returns 60 on St. Tib's Day with a range of (1, 365) or (1, 366), proleptic-month
 *  includes St. Tib's Day in the first month, while epoch-day, year, proleptic-year and era all operate as normal.
 * </ul>
 * <p>
 * When calculations are performed, the fundamental rule is that St. Tib's Day is treated as being halfway
 * between the 59th and 60th day of the first month (and between day-of-week 4 and 5).
 * Plus, minus and until calculations on weeks, months and years operate on the full days, therefore they
 * ignore St. Tib's Day, and only calculations starting on St. Tib's Day can result in St. Tib's Day.
 * Plus, minus and until calculations on days operate on real days and do not ignore St. Tib's Day.
 * <p>
 * For example, adding one week to the 59th day of the first month results in the 64th day of the first month,
 * skipping over St. Tib's Day. Adding one week to St. Tib's Day results in a day between the 64th and 65th day
 * of the first month, which is rounded down to the previous valid date, which is the 64th day of the first month.
 * The same logic applies to months and years.
 * <p>
 * The rules for setting a date field are very similar.
 * For example, if the base date is day 59 of month 1 (day-of-week 4), and the day-of-week is set to 5,
 * the result is day 60, ie. St. Tib's Day is ignored. However, if it is set to 0, the result is St. Tib's Day.
 * Note that setting the value to zero is only allowed in a leap year, otherwise a {@code DateTimeException} is thrown.
 * <p>
 * When the base date is St. Tib's Day, setting the field to zero retains St. Tib's Day,
 * while setting any other value simply selects that value.
 * If the year is changed to a non-leap year, St. Tib's Day is lost and the date is adjusted to the previous valid day.
 * If the year is changed to a leap year, St. Tib's Day is retained.
 * Setting an aligned-week field beyond the end of the month overflows into the next month.
 * <p>
 * The period between two dates contains years, months and days only, as {@code ChronoPeriod} cannot hold weeks.
 * Adding the period to the start date always gives the end date.
 *
 * <h3>Valid range</h3>
 * The supported range is {@code 1-1-01 (Discordian)} to {@code +999,999-5-73 (Discordian)}.
 * This corresponds to the ISO dates {@code -1165-01-01 (ISO)} to {@code +998833-12-31 (ISO)}.
 * Attempting to create or calculate a date outside this range throws {@code DateTimeException}.
 *
 * <h3>Implementation Requirements</h3>
 * This class is immutable and thread-safe.
 */
public final class DiscordianChronology
        extends AbstractChronology
        implements Serializable {

    /**
     * Singleton instance of the Discordian chronology.
     */
    public static final DiscordianChronology INSTANCE = new DiscordianChronology();

    /**
     * Serialization version.
     */
    private static final long serialVersionUID = 1075529146344250850L;
    /**
     * Offset from ISO 0
     */
    static final int OFFSET_FROM_ISO_0000 = 1166;
    /**
     * Days in a regular month.
     */
    static final int DAYS_IN_MONTH = 73;
    /**
     * Days in a regular week.
     */
    static final int DAYS_IN_WEEK = 5;
    /**
     * Weeks in a month.
     */
    static final int WEEKS_IN_MONTH = 15;
    /**
     * Weeks in a year.
     */
    static final int WEEKS_IN_YEAR = 73;
    /**
     * Months in a regular year.
     */
    static final int MONTHS_IN_YEAR = 5;
    /**
     * The fields resolved by this chronology rather than the inherited resolver.
     */
    private static final ChronoField[] WEEK_FIELDS = {
        ALIGNED_WEEK_OF_MONTH, ALIGNED_WEEK_OF_YEAR, ALIGNED_DAY_OF_WEEK_IN_MONTH, ALIGNED_DAY_OF_WEEK_IN_YEAR,
        DAY_OF_WEEK};
    /**
     * Range of day-of-week.
     */
    private static final ValueRange DAY_OF_WEEK_RANGE = ValueRange.of(0, 1, 0, DAYS_IN_WEEK);
    /**
     * Range of day-of-month.
     */
    static final ValueRange DAY_OF_MONTH_RANGE = ValueRange.of(0, 1, 0, DAYS_IN_MONTH);
    /**
     * Range of week-of-month.
     */
    private static final ValueRange WEEK_OF_MONTH_RANGE = ValueRange.of(0, 1, 0, WEEKS_IN_MONTH);
    /**
     * Range of week-of-year.
     */
    private static final ValueRange WEEK_OF_YEAR_RANGE = ValueRange.of(0, 1, 0, WEEKS_IN_YEAR);
    /**
     * Range of month-of-year.
     */
    static final ValueRange MONTH_OF_YEAR_RANGE = ValueRange.of(0, 1, 0, MONTHS_IN_YEAR);
    /**
     * Range of proleptic-year.
     */
    static final ValueRange YEAR_RANGE = ValueRange.of(1, 999_999);
    /**
     * Range of eras.
     */
    private static final ValueRange ERA_RANGE = ValueRange.of(1, 1);
    /**
     * Range of proleptic month, which starts at 5 because the chronology starts at year 1.
     */
    private static final ValueRange PROLEPTIC_MONTH_RANGE =
            ValueRange.of(MONTHS_IN_YEAR, (long) 999_999 * MONTHS_IN_YEAR + MONTHS_IN_YEAR - 1);
    /**
     * Range of epoch day.
     */
    static final ValueRange EPOCH_DAY_RANGE = ValueRange.of(-1_145_035, 364_097_099);

    /**
     * Private constructor, that is public to satisfy the {@code ServiceLoader}.
     * @deprecated Use the singleton {@link #INSTANCE} instead.
     */
    @Deprecated
    public DiscordianChronology() {
    }

    /**
     * Resolve singleton.
     *
     * @return the singleton instance, not null
     */
    private Object readResolve() {
        return INSTANCE;
    }

    //-----------------------------------------------------------------------
    /**
     * Gets the ID of the chronology - 'Discordian'.
     * <p>
     * The ID uniquely identifies the {@code Chronology}.
     * It can be used to lookup the {@code Chronology} using {@link Chronology#of(String)}.
     *
     * @return the chronology ID - 'Discordian'
     * @see #getCalendarType()
     */
    @Override
    public String getId() {
        return "Discordian";
    }

    /**
     * Gets the calendar type of the underlying calendar system - 'discordian'.
     * <p>
     * The <em>Unicode Locale Data Markup Language (LDML)</em> specification
     * does not define an identifier for the Discordian calendar, but were it to
     * do so, 'discordian' is highly likely to be chosen.
     *
     * @return the calendar system type - 'discordian'
     * @see #getId()
     */
    @Override
    public String getCalendarType() {
        return "discordian";
    }

    //-----------------------------------------------------------------------
    /**
     * Obtains a local date in Discordian calendar system from the
     * era, year-of-era, month-of-year and day-of-month fields.
     *
     * @param era  the Discordian era, not null
     * @param yearOfEra  the year-of-era
     * @param month  the month-of-year, from 1 to 5, or 0 for St.Tib's Day
     * @param dayOfMonth  the day-of-month, from 1 to 73, or 0 for St.Tib's Day
     * @return the Discordian local date, not null
     * @throws DateTimeException if unable to create the date
     * @throws ClassCastException if the {@code era} is not a {@code DiscordianEra}
     */
    @Override
    public DiscordianDate date(Era era, int yearOfEra, int month, int dayOfMonth) {
        return date(prolepticYear(era, yearOfEra), month, dayOfMonth);
    }

    /**
     * Obtains a local date in Discordian calendar system from the
     * proleptic-year, month-of-year and day-of-month fields.
     *
     * @param prolepticYear  the proleptic-year
     * @param month  the month-of-year, from 1 to 5, or 0 for St.Tib's Day
     * @param dayOfMonth  the day-of-month, from 1 to 73, or 0 for St.Tib's Day
     * @return the Discordian local date, not null
     * @throws DateTimeException if unable to create the date
     */
    @Override
    public DiscordianDate date(int prolepticYear, int month, int dayOfMonth) {
        return DiscordianDate.of(prolepticYear, month, dayOfMonth);
    }

    /**
     * Obtains a local date in Discordian calendar system from the
     * era, year-of-era and day-of-year fields.
     *
     * @param era  the Discordian era, not null
     * @param yearOfEra  the year-of-era
     * @param dayOfYear  the day-of-year, count includes St.Tib's Day
     * @return the Discordian local date, not null
     * @throws DateTimeException if unable to create the date
     * @throws ClassCastException if the {@code era} is not a {@code DiscordianEra}
     */
    @Override
    public DiscordianDate dateYearDay(Era era, int yearOfEra, int dayOfYear) {
        return dateYearDay(prolepticYear(era, yearOfEra), dayOfYear);
    }

    /**
     * Obtains a local date in the Discordian calendar system from the
     * proleptic-year and day-of-year fields.
     *
     * @param prolepticYear  the proleptic-year
     * @param dayOfYear  the day-of-year, count includes St.Tib's Day
     * @return the Discordian local date, not null
     * @throws DateTimeException if unable to create the date
     */
    @Override
    public DiscordianDate dateYearDay(int prolepticYear, int dayOfYear) {
        return DiscordianDate.ofYearDay(prolepticYear, dayOfYear);
    }

    /**
     * Obtains a local date in the Discordian calendar system from the epoch-day.
     *
     * @param epochDay  the epoch day
     * @return the Discordian local date, not null
     * @throws DateTimeException if unable to create the date
     */
    @Override  // override with covariant return type
    public DiscordianDate dateEpochDay(long epochDay) {
        return DiscordianDate.ofEpochDay(epochDay);
    }

    //-------------------------------------------------------------------------
    /**
     * Obtains the current Discordian local date from the system clock in the default time-zone.
     * <p>
     * This will query the {@link Clock#systemDefaultZone() system clock} in the default
     * time-zone to obtain the current date.
     * <p>
     * Using this method will prevent the ability to use an alternate clock for testing
     * because the clock is hard-coded.
     *
     * @return the current Discordian local date using the system clock and default time-zone, not null
     * @throws DateTimeException if unable to create the date
     */
    @Override  // override with covariant return type
    public DiscordianDate dateNow() {
        return DiscordianDate.now();
    }

    /**
     * Obtains the current Discordian local date from the system clock in the specified time-zone.
     * <p>
     * This will query the {@link Clock#system(ZoneId) system clock} to obtain the current date.
     * Specifying the time-zone avoids dependence on the default time-zone.
     * <p>
     * Using this method will prevent the ability to use an alternate clock for testing
     * because the clock is hard-coded.
     *
     * @param zone  the zone ID to use, not null
     * @return the current Discordian local date using the system clock, not null
     * @throws DateTimeException if unable to create the date
     */
    @Override  // override with covariant return type
    public DiscordianDate dateNow(ZoneId zone) {
        return DiscordianDate.now(zone);
    }

    /**
     * Obtains the current Discordian local date from the specified clock.
     * <p>
     * This will query the specified clock to obtain the current date - today.
     * Using this method allows the use of an alternate clock for testing.
     * The alternate clock may be introduced using {@link Clock dependency injection}.
     *
     * @param clock  the clock to use, not null
     * @return the current Discordian local date, not null
     * @throws DateTimeException if unable to create the date
     */
    @Override  // override with covariant return type
    public DiscordianDate dateNow(Clock clock) {
        return DiscordianDate.now(clock);
    }

    //-------------------------------------------------------------------------
    /**
     * Obtains a Discordian local date from another date-time object.
     *
     * @param temporal  the date-time object to convert, not null
     * @return the Discordian local date, not null
     * @throws DateTimeException if unable to create the date
     */
    @Override
    public DiscordianDate date(TemporalAccessor temporal) {
        return DiscordianDate.from(temporal);
    }

    /**
     * Obtains a Discordian local date-time from another date-time object.
     *
     * @param temporal  the date-time object to convert, not null
     * @return the Discordian local date-time, not null
     * @throws DateTimeException if unable to create the date-time
     */
    @Override
    @SuppressWarnings("unchecked")
    public ChronoLocalDateTime<DiscordianDate> localDateTime(TemporalAccessor temporal) {
        return (ChronoLocalDateTime<DiscordianDate>) super.localDateTime(temporal);
    }

    /**
     * Obtains a Discordian zoned date-time from another date-time object.
     *
     * @param temporal  the date-time object to convert, not null
     * @return the Discordian zoned date-time, not null
     * @throws DateTimeException if unable to create the date-time
     */
    @Override
    @SuppressWarnings("unchecked")
    public ChronoZonedDateTime<DiscordianDate> zonedDateTime(TemporalAccessor temporal) {
        return (ChronoZonedDateTime<DiscordianDate>) super.zonedDateTime(temporal);
    }

    /**
     * Obtains a Discordian zoned date-time in this chronology from an {@code Instant}.
     *
     * @param instant  the instant to create the date-time from, not null
     * @param zone  the time-zone, not null
     * @return the Discordian zoned date-time, not null
     * @throws DateTimeException if the result exceeds the supported range
     */
    @Override
    @SuppressWarnings("unchecked")
    public ChronoZonedDateTime<DiscordianDate> zonedDateTime(Instant instant, ZoneId zone) {
        return (ChronoZonedDateTime<DiscordianDate>) super.zonedDateTime(instant, zone);
    }

    //-----------------------------------------------------------------------
    /**
     * Checks if the specified year is a leap year.
     * <p>
     * A Discordian proleptic-year is leap if the remainder after subtracting 1166 and dividing by four equals zero.
     * There are two special cases.
     * If the year minus 1166 is divisible by 100 it is not a leap year, unless
     * it is also divisible by 400, when it is a leap year.
     * These rules produce leap days on the same dates as the ISO-8601 calendar system.
     *
     * @param prolepticYear  the proleptic-year to check, not validated for range
     * @return true if the year is a leap year
     */
    @Override
    public boolean isLeapYear(long prolepticYear) {
        long offsetYear = prolepticYear - OFFSET_FROM_ISO_0000;
        return (offsetYear % 4 == 0) && ((offsetYear % 400 == 0) || (offsetYear % 100 != 0));
    }

    @Override
    public int prolepticYear(Era era, int yearOfEra) {
        if (!DiscordianEra.YOLD.equals(era)) {
            throw new ClassCastException("Era must be DiscordianEra.YOLD");
        }
        return YEAR_RANGE.checkValidIntValue(yearOfEra, ChronoField.YEAR_OF_ERA);
    }

    @Override
    public DiscordianEra eraOf(int era) {
        return DiscordianEra.of(era);
    }

    @Override
    public List<Era> eras() {
        return Arrays.asList(DiscordianEra.values());
    }

    //-----------------------------------------------------------------------
    @Override
    public ValueRange range(ChronoField field) {
        switch (field) {
            case ALIGNED_DAY_OF_WEEK_IN_YEAR:
            case ALIGNED_DAY_OF_WEEK_IN_MONTH:
            case DAY_OF_WEEK:
                return DAY_OF_WEEK_RANGE;
            case ALIGNED_WEEK_OF_MONTH:
                return WEEK_OF_MONTH_RANGE;
            case ALIGNED_WEEK_OF_YEAR:
                return WEEK_OF_YEAR_RANGE;
            case DAY_OF_MONTH:
                return DAY_OF_MONTH_RANGE;
            case EPOCH_DAY:
                return EPOCH_DAY_RANGE;
            case ERA:
                return ERA_RANGE;
            case MONTH_OF_YEAR:
                return MONTH_OF_YEAR_RANGE;
            case PROLEPTIC_MONTH:
                return PROLEPTIC_MONTH_RANGE;
            case YEAR_OF_ERA:
            case YEAR:
                return YEAR_RANGE;
            default:
                break;
        }
        return field.range();
    }

    //-----------------------------------------------------------------------
    @Override  // override for return type
    public @Nullable DiscordianDate resolveDate(Map<TemporalField, Long> fieldValues, ResolverStyle resolverStyle) {
        // The inherited resolver handles epoch-day, proleptic-month, year-of-era, era and other common fields.
        // The week fields are withheld from it, as the inherited aligned-week handling assumes 7 day weeks,
        // and are resolved here if the inherited resolver could not produce a date.
        Map<TemporalField, Long> weekValues = new HashMap<>();
        for (ChronoField field : WEEK_FIELDS) {
            Long value = fieldValues.remove(field);
            if (value != null) {
                weekValues.put(field, value);
            }
        }
        DiscordianDate date = (DiscordianDate) super.resolveDate(fieldValues, resolverStyle);
        fieldValues.putAll(weekValues);
        if (date != null) {
            return date;
        }
        return resolveWeekFields(fieldValues, resolverStyle);
    }

    // Weeks have 5 days and St. Tib's Day is outside any week, so it is the only date with week and day-of-week 0.
    // All other dates are found by counting the 365 regular days of a year, which never include St. Tib's Day.
    // The month form uses only the month-aligned fields, as DAY_OF_WEEK is aligned to the year, not the month.
    private @Nullable DiscordianDate resolveWeekFields(Map<TemporalField, Long> fieldValues, ResolverStyle resolverStyle) {
        boolean monthForm = fieldValues.containsKey(ALIGNED_WEEK_OF_MONTH) &&
                fieldValues.containsKey(MONTH_OF_YEAR) && fieldValues.containsKey(ALIGNED_DAY_OF_WEEK_IN_MONTH);
        ChronoField weekField = monthForm ? ALIGNED_WEEK_OF_MONTH : ALIGNED_WEEK_OF_YEAR;
        ChronoField dowField = monthForm ? ALIGNED_DAY_OF_WEEK_IN_MONTH :
                (fieldValues.containsKey(ALIGNED_DAY_OF_WEEK_IN_YEAR) ? ALIGNED_DAY_OF_WEEK_IN_YEAR : DAY_OF_WEEK);
        Long year = fieldValues.get(YEAR);
        Long week = fieldValues.get(weekField);
        Long dow = fieldValues.get(dowField);
        if (year == null || week == null || dow == null || fieldValues.containsKey(monthForm ? DAY_OF_MONTH : DAY_OF_YEAR)) {
            return null;
        }
        long month = monthForm ? fieldValues.get(MONTH_OF_YEAR) : 1;
        int y = YEAR_RANGE.checkValidIntValue(year, YEAR);
        boolean lenient = resolverStyle == ResolverStyle.LENIENT;
        if (!lenient) {
            MONTH_OF_YEAR_RANGE.checkValidValue(month, MONTH_OF_YEAR);
            range(weekField).checkValidValue(week, weekField);
            range(dowField).checkValidValue(dow, dowField);
        }
        boolean tibsFields = week == 0 && dow == 0 && (!monthForm || month == 0);
        if (tibsFields && isLeapYear(y)) {
            clearWeekFields(fieldValues, monthForm, weekField, dowField);
            return date(y, 0, 0);
        }
        if (!lenient && (tibsFields || week == 0 || dow == 0 || (monthForm && month == 0))) {
            throw new DateTimeException("Invalid week fields for St. Tib's Day: year " + y + ", week " + week + ", day-of-week " + dow);
        }
        long regularDay = Math.addExact(
                Math.addExact(Math.multiplyExact(Math.subtractExact(month, 1), DAYS_IN_MONTH), Math.multiplyExact(Math.subtractExact(week, 1), DAYS_IN_WEEK)),
                Math.subtractExact(dow, 1));
        int daysInRegularYear = DAYS_IN_MONTH * MONTHS_IN_YEAR;
        int newYear = YEAR_RANGE.checkValidIntValue(Math.addExact(y, Math.floorDiv(regularDay, daysInRegularYear)), YEAR);
        int dayOfYear = (int) Math.floorMod(regularDay, daysInRegularYear);
        int newMonth = dayOfYear / DAYS_IN_MONTH + 1;
        if (resolverStyle == ResolverStyle.STRICT && (newYear != y || (monthForm && newMonth != month))) {
            throw new DateTimeException("Strict mode rejected resolved date as it is in a different " + (newYear != y ? "year" : "month"));
        }
        clearWeekFields(fieldValues, monthForm, weekField, dowField);
        return date(newYear, newMonth, dayOfYear % DAYS_IN_MONTH + 1);
    }

    private static void clearWeekFields(Map<TemporalField, Long> fieldValues, boolean monthForm, ChronoField weekField, ChronoField dowField) {
        fieldValues.remove(YEAR);
        if (monthForm) {
            fieldValues.remove(MONTH_OF_YEAR);
        }
        fieldValues.remove(weekField);
        fieldValues.remove(dowField);
    }

}
