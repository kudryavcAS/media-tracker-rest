package io.github.kudryavcAS.mediatracker.model;

public enum ChartGrouping {
    DAY("day"),
    WEEK("week"),
    MONTH("month"),
    YEAR("year");

    private final String sqlUnit;

    ChartGrouping(String sqlUnit) {
        this.sqlUnit = sqlUnit;
    }

    public String getSqlUnit() {
        return sqlUnit;
    }
}