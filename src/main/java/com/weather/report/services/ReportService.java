package com.weather.report.services;

import java.time.LocalDateTime;

import com.weather.report.reports.Report.Range;

public class ReportService implements Range<LocalDateTime> {
    private LocalDateTime start;
    private LocalDateTime end;
    private boolean last;

    public ReportService(LocalDateTime start, LocalDateTime end, boolean last) {
        this.start = start;
        this.end = end;
        this.last = last;
    }

    @Override
    public LocalDateTime getStart() {
        return start;
    }

    @Override
    public LocalDateTime getEnd() {
        return end;
    }

    @Override
    public boolean contains(LocalDateTime value) {
        if (last) {
            return !value.isBefore(start) && !value.isAfter(end);
        } else {
            return !value.isBefore(start) && value.isBefore(end);
        }
    }
}
