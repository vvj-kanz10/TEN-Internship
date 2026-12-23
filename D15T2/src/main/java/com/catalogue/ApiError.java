package com.catalogue;

import java.time.Instant;
import java.util.Map;

/** The one shape every error response uses. */
public record ApiError(Instant timestamp, int status, String error, String message,
                       String path, String traceId, Map<String, String> fields) { }
