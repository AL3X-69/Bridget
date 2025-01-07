package dev.alex6.bridget.notion.entities.properties;

public class Rollup {

    public enum Function {
        AVERAGE,
        CHECKED,
        COUNT,
        COUNT_PER_GROUP,
        COUNT_VALUES,
        DATE_RANGE,
        EARLIEST_DATE,
        EMPTY,
        LATEST_DATE,
        MAX,
        MEDIAN,
        MIN,
        NOT_EMPTY,
        PERCENT_CHECKED,
        PERCENT_EMPTY,
        PERCENT_NOT_EMPTY,
        PERCENT_PER_GROUP,
        PERCENT_UNCHECKED,
        RANGE,
        SHOW_ORIGINAL,
        SHOW_UNIQUE,
        SUM,
        UNCHECKED,
        UNIQUE
    }

    public enum Type {
        ARRAY,
        DATE,
        INCOMPLETE,
        NUMBER,
        UNSUPPORTED
    }
}
