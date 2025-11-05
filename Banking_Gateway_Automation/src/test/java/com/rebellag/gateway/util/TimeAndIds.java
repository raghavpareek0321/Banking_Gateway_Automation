package com.rebellag.gateway.util;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class TimeAndIds {
    public static String utcTxDateYYYYMMDD() {
        return DateTimeFormatter.ofPattern("yyyyMMdd").format(LocalDate.now(ZoneOffset.UTC));
    }
    public static String epochMillis() {
        return String.valueOf(Instant.now().toEpochMilli());
    }
    public static String uuid() {
        return UUID.randomUUID().toString();
    }
    public static String tsForFilename() {
        return DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(Instant.now().atZone(ZoneOffset.UTC));
    }
}
