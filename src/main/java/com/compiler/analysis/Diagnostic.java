package com.compiler.analysis;

/** A finding produced while checking project relationships. */
public final class Diagnostic {

    public enum Severity {
        WARNING,
        ERROR
    }

    private final Severity severity;
    private final String code;
    private final String message;
    private final int lineNumber;

    public Diagnostic(
            Severity severity,
            String code,
            String message,
            int lineNumber) {

        if (severity == null) {
            throw new IllegalArgumentException("severity cannot be null");
        }

        this.severity = severity;
        this.code = requireText(code, "code");
        this.message = requireText(message, "message");
        this.lineNumber = lineNumber;
    }

    public Severity getSeverity() {
        return severity;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    @Override
    public String toString() {
        String location = lineNumber > 0 ? " at line " + lineNumber : "";
        return severity + " [" + code + "]" + location + ": " + message;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank");
        }

        return value;
    }
}
