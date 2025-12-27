package com.weather.report.repositories;

import com.weather.report.model.entities.Measurement;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class MeasurementRepository extends CRUDRepository<Measurement, Long> {

  public static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
  public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(DATE_FORMAT);

  public MeasurementRepository() {
    super(Measurement.class);
  }

  public List<Measurement> readByNetwork(String networkCode, String startDateTime, String endDateTime) {
    LocalDateTime start = startDateTime != null ? LocalDateTime.parse(startDateTime, FORMATTER) : null;
    LocalDateTime end = endDateTime != null ? LocalDateTime.parse(endDateTime, FORMATTER) : null;

    return read().stream()
        .filter(m -> networkCode.equals(m.getNetworkCode()))
        .filter(m -> (start == null || !m.getTimestamp().isBefore(start))
            && (end == null || !m.getTimestamp().isAfter(end)))
        .toList();
  }

  public List<Measurement> readByGateway(String gatewayCode, String startDateTime, String endDateTime) {
    LocalDateTime start = startDateTime != null ? LocalDateTime.parse(startDateTime, FORMATTER) : null;
    LocalDateTime end = endDateTime != null ? LocalDateTime.parse(endDateTime, FORMATTER) : null;

    return read().stream()
        .filter(m -> gatewayCode.equals(m.getGatewayCode()))
        .filter(m -> (start == null || !m.getTimestamp().isBefore(start))
            && (end == null || !m.getTimestamp().isAfter(end)))
        .collect(Collectors.toList());
  }


}
