package com.restaurant.util;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Reads and formats order timestamps in Indian Standard Time (IST). */
public final class TimeDisplay {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy, hh:mm:ss a", Locale.ENGLISH);

    private TimeDisplay() {}

    /**
     * Converts a JDBC {@link Timestamp} to IST wall-clock (never uses the JVM default zone,
     * which caused wrong times when the app server was not set to Asia/Kolkata).
     */
    public static LocalDateTime fromSqlTimestamp(Timestamp ts) {
        if (ts == null) {
            return null;
        }
        return ts.toInstant().atZone(IST).toLocalDateTime();
    }

    /**
     * ISO-8601 with IST offset for JSON (browsers parse reliably with {@code new Date(...)}).
     */
    public static String toIsoOffsetIst(LocalDateTime ldt) {
        if (ldt == null) {
            return "";
        }
        return ldt.atZone(IST).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }

    /**
     * Human-readable IST string for JSP tables and receipts.
     */
    public static String formatIst(LocalDateTime ldt) {
        if (ldt == null) {
            return "";
        }
        ZonedDateTime z = ldt.atZone(IST);
        return z.format(FMT) + " IST";
    }
}
