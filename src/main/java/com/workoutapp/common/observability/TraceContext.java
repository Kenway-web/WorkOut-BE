package com.workoutapp.common.observability;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;

@Component
public class TraceContext {
    private static final String TRACE_ID_KEY = "traceId";
    private static final String SPAN_ID_KEY = "spanId";

    public void setTraceId(String traceId) {
        MDC.put(TRACE_ID_KEY, traceId);
    }

    public void setSpanId(String spanId) {
        MDC.put(SPAN_ID_KEY, spanId);
    }

    public String getTraceId() {
        return MDC.get(TRACE_ID_KEY);
    }

    public String getSpanId() {
        return MDC.get(SPAN_ID_KEY);
    }

    public void clear() {
        MDC.clear();
    }
}


