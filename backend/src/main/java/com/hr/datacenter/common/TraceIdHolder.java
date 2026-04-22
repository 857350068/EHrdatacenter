package com.hr.datacenter.common;

import java.util.UUID;

public final class TraceIdHolder {
    private static final ThreadLocal<String> TRACE_ID = new ThreadLocal<>();

    private TraceIdHolder() {
    }

    public static void set(String traceId) {
        TRACE_ID.set(traceId);
    }

    public static String getOrCreate() {
        String current = TRACE_ID.get();
        if (current == null || current.trim().isEmpty()) {
            current = "trace-" + UUID.randomUUID().toString().replace("-", "");
            TRACE_ID.set(current);
        }
        return current;
    }

    public static void clear() {
        TRACE_ID.remove();
    }
}
