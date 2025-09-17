package com.tarantula.model;

/**
 * Enum representing test execution results
 * Java 11 Compatible Version
 */
public enum ResultType {
    NOT_RUN("Not Run", "not_run"),
    PASSED("Passed", "passed"),
    FAILED("Failed", "failed"), 
    SKIPPED("Skipped", "skipped"),
    BLOCKED("Blocked", "blocked");

    private final String displayName;
    private final String dbValue;

    ResultType(String displayName, String dbValue) {
        this.displayName = displayName;
        this.dbValue = dbValue;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDbValue() {
        return dbValue;
    }

    public static ResultType fromDbValue(String dbValue) {
        for (ResultType type : values()) {
            if (type.dbValue.equals(dbValue)) {
                return type;
            }
        }
        return NOT_RUN;
    }
}