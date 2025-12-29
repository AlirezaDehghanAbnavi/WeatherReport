package com.weather.report.reports.Impl;

import com.weather.report.reports.Report.Range;

public class RangeImpl<T extends Comparable<T>> implements Range<T>, Comparable<RangeImpl<T>>{

    private final T start;
    private final T end;
    private final boolean isLastBucket;

    public RangeImpl(T start, T end, boolean isLastBucket) {
        this.start = start;
        this.end = end;
        this.isLastBucket = isLastBucket;
    }

    @Override
    public T getStart() {
        return start;
    }

    @Override
    public T getEnd() {
        return end;
    }

    @Override
    public boolean contains(T value) {
        if (value == null){
            return false;
        }
        if (value.compareTo(start) < 0){
            return false;
        }

        if (isLastBucket) {
            return value.compareTo(end) <= 0;
        } else {
            return value.compareTo(end) < 0;
        }
    }

    @Override
    public int compareTo(RangeImpl<T> other) {
        return this.start.compareTo(other.start);
    }

    @Override
    public String toString() {
        return "[" + start + "," + end + (isLastBucket ? "]" : ")");
    }
}
