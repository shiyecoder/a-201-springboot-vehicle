package com.vehicle.utils;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * 全局时间格式化工具类
 * 统一处理系统中所有时间格式
 */
public class DateUtils {

    /** 日期时间格式：yyyy-MM-dd HH:mm:ss */
    public static final String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /** 日期格式：yyyy-MM-dd */
    public static final String DATE_PATTERN = "yyyy-MM-dd";

    /** 时间格式：HH:mm:ss */
    public static final String TIME_PATTERN = "HH:mm:ss";

    /** 年月格式：yyyy-MM */
    public static final String MONTH_PATTERN = "yyyy-MM";

    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern(DATETIME_PATTERN);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DATE_PATTERN);
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern(MONTH_PATTERN);

    /**
     * 格式化LocalDateTime为日期时间字符串
     * @param dateTime LocalDateTime对象
     * @return 格式化后的字符串（yyyy-MM-dd HH:mm:ss）
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return null;
        return dateTime.format(DATETIME_FORMATTER);
    }

    /**
     * 格式化LocalDate为日期字符串
     * @param date LocalDate对象
     * @return 格式化后的字符串（yyyy-MM-dd）
     */
    public static String formatDate(LocalDate date) {
        if (date == null) return null;
        return date.format(DATE_FORMATTER);
    }

    /**
     * 格式化Date对象为日期时间字符串
     * @param date Date对象
     * @return 格式化后的字符串
     */
    public static String formatDate(Date date) {
        if (date == null) return null;
        SimpleDateFormat sdf = new SimpleDateFormat(DATETIME_PATTERN);
        return sdf.format(date);
    }

    /**
     * 格式化Date对象为指定格式
     * @param date Date对象
     * @param pattern 格式模式
     * @return 格式化后的字符串
     */
    public static String formatDate(Date date, String pattern) {
        if (date == null) return null;
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        return sdf.format(date);
    }

    /**
     * 解析日期时间字符串为LocalDateTime
     * @param dateTimeStr 日期时间字符串
     * @return LocalDateTime对象
     */
    public static LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.isEmpty()) return null;
        return LocalDateTime.parse(dateTimeStr, DATETIME_FORMATTER);
    }

    /**
     * 解析日期字符串为LocalDate
     * @param dateStr 日期字符串
     * @return LocalDate对象
     */
    public static LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;
        return LocalDate.parse(dateStr, DATE_FORMATTER);
    }

    /**
     * 获取当前日期时间字符串
     * @return 当前日期时间（yyyy-MM-dd HH:mm:ss）
     */
    public static String now() {
        return LocalDateTime.now().format(DATETIME_FORMATTER);
    }

    /**
     * 获取当前日期字符串
     * @return 当前日期（yyyy-MM-dd）
     */
    public static String today() {
        return LocalDate.now().format(DATE_FORMATTER);
    }

    /**
     * 获取当前月份字符串
     * @return 当前月份（yyyy-MM）
     */
    public static String currentMonth() {
        return LocalDate.now().format(MONTH_FORMATTER);
    }
}
