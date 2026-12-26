package com.venkat.orders;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

/**
 * The error body YOUR api returns.
 *
 * Two shapes, one type:
 *   - a single-fault error (your InvalidOrderException handler) leaves `fields` null
 *   - a validation failure fills `fields` with one entry per broken rule
 *
 * @JsonInclude(NON_NULL) drops null components from the JSON, so the single-fault
 * body stays exactly as it was - no "fields": null appearing in every error you
 * have already shipped. Changing an error shape is an API change; this keeps it
 * additive.
 *
 * The 5-argument constructor is a SECONDARY constructor. A record generates the
 * canonical one from its components; you may add others, and each must delegate
 * to the canonical one with this(...). That is how the three handlers you already
 * wrote keep compiling without edits.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<FieldIssue> fields
) {
    /** Single-fault errors: no per-field detail. */
    public ApiError(Instant timestamp, int status, String error, String message, String path) {
        this(timestamp, status, error, message, path, null);
    }

    /** One broken rule, named by the field it was broken on. */
    public record FieldIssue(String field, String message) { }
}
