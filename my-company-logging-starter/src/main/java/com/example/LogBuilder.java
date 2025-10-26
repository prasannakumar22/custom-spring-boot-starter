package com.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.util.HashMap;
import java.util.Map;

public class LogBuilder {

    private final String message;
    private final Map<String, String> fields = new HashMap<>();
    private final Logger logger;

    private LogBuilder(Class<?> clazz, String message) {
        this.logger = LoggerFactory.getLogger(clazz);
        this.message = message;
    }

    public static LogBuilder info(Class<?> clazz, String message) {
        return new LogBuilder(clazz, message);
    }

    public static LogBuilder info(String message) {
        // Infer caller class (advanced) or require explicit class
        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
        Class<?> caller = getCallingClass(stack, LogBuilder.class.getName());
        return new LogBuilder(caller, message);
    }

    private static Class<?> getCallingClass(StackTraceElement[] stack, String className) {
        for (int i = 2; i < stack.length; i++) {
            if (!stack[i].getClassName().equals(className)) {
                try {
                    return Class.forName(stack[i].getClassName());
                } catch (ClassNotFoundException ignored) {
                    return LogBuilder.class; // fallback
                }
            }
        }
        return LogBuilder.class;
    }

    public LogBuilder field(String key, Object value) {
        fields.put(key, value == null ? "null" : value.toString());
        return this;
    }

    public void log() {
        // Save previous MDC state
        Map<String, String> previous = MDC.getCopyOfContextMap();
        try {
            // Set custom fields
            fields.forEach(MDC::put);
            logger.info(message);
        } finally {
            // Restore MDC
            if (previous != null) {
                MDC.setContextMap(previous);
            } else {
                MDC.clear();
            }
        }
    }

    // Add error(), warn(), debug() as needed
}