package com.weather.report.operations.Impl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

import com.weather.report.WeatherReport;
import com.weather.report.exceptions.ElementNotFoundException;
import com.weather.report.exceptions.IdAlreadyInUseException;
import com.weather.report.exceptions.InvalidInputDataException;
import com.weather.report.exceptions.UnauthorizedException;
import com.weather.report.model.ThresholdType;
import com.weather.report.model.UserType;
import com.weather.report.model.entities.Measurement;
import com.weather.report.model.entities.Sensor;
import com.weather.report.model.entities.Threshold;
import com.weather.report.model.entities.User;
import com.weather.report.operations.SensorOperations;
import com.weather.report.repositories.CRUDRepository;
import com.weather.report.repositories.MeasurementRepository;
import com.weather.report.reports.Report;
import com.weather.report.reports.SensorReport;
import com.weather.report.reports.SensorReportImpl;
import com.weather.report.services.AlertingService;

public class SensorOperationsImplementation implements SensorOperations {

  private static final String SENSOR_CODE_REGEX = "^S_\\d{6}$";
  private final CRUDRepository<Sensor, String> sensorRepository = new CRUDRepository<>(Sensor.class);
  private final CRUDRepository<User, String> userRepository = new CRUDRepository<>(User.class);
  private final MeasurementRepository measurementRepository = new MeasurementRepository();

  private void ensureMaintainer(String username) throws UnauthorizedException {
    if (username == null) {
      throw new UnauthorizedException("Username is required");
    }
    User user = userRepository.read(username);
    if (user == null || user.getType() != UserType.MAINTAINER) {
      throw new UnauthorizedException("User not authorized");
    }
  }

  private void validateCode(String code) throws InvalidInputDataException {
    if (code == null || !code.matches(SENSOR_CODE_REGEX)) {
      throw new InvalidInputDataException("Invalid sensor code");
    }
  }

  @Override
  public Sensor createSensor(String code, String name, String description, String username)
      throws IdAlreadyInUseException, InvalidInputDataException, UnauthorizedException {
    validateCode(code);
    ensureMaintainer(username);

    if (sensorRepository.read(code) != null) {
      throw new IdAlreadyInUseException("Sensor code already exists");
    }

    Sensor sensor = new Sensor(code, name, description);
    sensor.setCreatedBy(username);
    sensor.setCreatedAt(LocalDateTime.now());
    return sensorRepository.create(sensor);
  }

  @Override
  public Sensor updateSensor(String code, String name, String description, String username)
      throws InvalidInputDataException, ElementNotFoundException, UnauthorizedException {
    validateCode(code);
    ensureMaintainer(username);

    Sensor sensor = sensorRepository.read(code);
    if (sensor == null) {
      throw new ElementNotFoundException("Sensor not found");
    }

    sensor.setName(name);
    sensor.setDescription(description);
    sensor.setModifiedBy(username);
    sensor.setModifiedAt(LocalDateTime.now());
    return sensorRepository.update(sensor);
  }

  @Override
  public Sensor deleteSensor(String code, String username)
      throws InvalidInputDataException, ElementNotFoundException, UnauthorizedException {
    validateCode(code);
    ensureMaintainer(username);

    Sensor sensor = sensorRepository.read(code);
    if (sensor == null) {
      throw new ElementNotFoundException("Sensor not found");
    }

    Sensor deleted = sensorRepository.delete(code);
    AlertingService.notifyDeletion(username, code, Sensor.class);
    return deleted;
  }

  @Override
  public Collection<Sensor> getSensors(String... sensorCodes) {
    List<Sensor> all = sensorRepository.read();
    if (sensorCodes == null || sensorCodes.length == 0) {
      return all;
    }
    Set<String> requested = Arrays.stream(sensorCodes).filter(Objects::nonNull).collect(Collectors.toSet());
    if (requested.isEmpty()) {
      return Collections.emptyList();
    }
    return all.stream().filter(s -> requested.contains(s.getCode())).collect(Collectors.toList());
  }

  @Override
  public Threshold createThreshold(String sensorCode, ThresholdType type, double value, String username)
      throws InvalidInputDataException, ElementNotFoundException, IdAlreadyInUseException, UnauthorizedException {
    validateCode(sensorCode);
    if (type == null) {
      throw new InvalidInputDataException("Threshold type is required");
    }
    ensureMaintainer(username);

    Sensor sensor = sensorRepository.read(sensorCode);
    if (sensor == null) {
      throw new ElementNotFoundException("Sensor not found");
    }
    if (sensor.getThreshold() != null) {
      throw new IdAlreadyInUseException("Threshold already exists");
    }

    Threshold threshold = new Threshold(type, value);
    sensor.setThreshold(threshold);
    sensorRepository.update(sensor);
    return threshold;
  }

  @Override
  public Threshold updateThreshold(String sensorCode, ThresholdType type, double value, String username)
      throws InvalidInputDataException, ElementNotFoundException, UnauthorizedException {
    validateCode(sensorCode);
    if (type == null) {
      throw new InvalidInputDataException("Threshold type is required");
    }
    ensureMaintainer(username);

    Sensor sensor = sensorRepository.read(sensorCode);
    if (sensor == null) {
      throw new ElementNotFoundException("Sensor not found");
    }
    Threshold threshold = sensor.getThreshold();
    if (threshold == null) {
      throw new ElementNotFoundException("Threshold not found");
    }

    threshold.setType(type);
    threshold.setValue(value);
    sensor.setThreshold(threshold);
    sensorRepository.update(sensor);
    return threshold;
  }

  @Override
  public SensorReport getSensorReport(String code, String startDate, String endDate)
      throws InvalidInputDataException, ElementNotFoundException {
    validateCode(code);

    Sensor sensor = sensorRepository.read(code);
    if (sensor == null) {
      throw new ElementNotFoundException("Sensor not found");
    }

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(WeatherReport.DATE_FORMAT);
    LocalDateTime start;
    LocalDateTime end;
    try {
      start = startDate == null ? null : LocalDateTime.parse(startDate, formatter);
      end = endDate == null ? null : LocalDateTime.parse(endDate, formatter);
    } catch (Exception e) {
      throw new InvalidInputDataException("Invalid date format");
    }

    List<Measurement> measurements = measurementRepository.read().stream()
        .filter(m -> code.equals(m.getSensorCode()))
        .filter(m -> (start == null || !m.getTimestamp().isBefore(start)))
        .filter(m -> (end == null || !m.getTimestamp().isAfter(end)))
        .collect(Collectors.toList());

    long total = measurements.size();
    if (total == 0) {
      return new SensorReportImpl(code, startDate, endDate, 0, 0, 0, 0, 0, 0, Collections.emptyList(),
          new TreeMap<>());
    }

    double mean = measurements.stream().mapToDouble(Measurement::getValue).average().orElse(0);
    double variance = 0;
    double stdDev = 0;

    if (measurements.size() >= 2) {
      double sumSq = measurements.stream()
          .mapToDouble(m -> Math.pow(m.getValue() - mean, 2))
          .sum();
      variance = sumSq / (measurements.size() - 1);
      stdDev = Math.sqrt(variance);
    }

    List<Measurement> outliers;
    if (stdDev == 0 || measurements.size() < 2) {
      outliers = Collections.emptyList();
    } else {
      double threshold = 2 * stdDev;
      outliers = measurements.stream()
          .filter(m -> Math.abs(m.getValue() - mean) >= threshold)
          .collect(Collectors.toList());
    }

    List<Measurement> nonOutliers = measurements.stream()
        .filter(m -> !outliers.contains(m))
        .collect(Collectors.toList());

    double minAll = measurements.stream().mapToDouble(Measurement::getValue).min().orElse(0);
    double maxAll = measurements.stream().mapToDouble(Measurement::getValue).max().orElse(0);

    double min = nonOutliers.stream().mapToDouble(Measurement::getValue).min().orElse(0);
    double max = nonOutliers.stream().mapToDouble(Measurement::getValue).max().orElse(0);

    TreeMap<Report.Range<Double>, Long> histogram = new TreeMap<>(
        (a, b) -> Double.compare(a.getStart(), b.getStart()));

    if (!nonOutliers.isEmpty()) {
      if (min == max) {
        histogram.put(new SensorReportImpl.RangeDouble(min, max, true), (long) nonOutliers.size());
      } else {
        double width = (max - min) / 20.0;
        for (int i = 0; i < 20; i++) {
          double rangeStart = min + i * width;
          double rangeEnd = (i == 19) ? max : rangeStart + width;
          boolean last = (i == 19);
          long count = nonOutliers.stream()
              .filter(m -> {
                double v = m.getValue();
                if (last) {
                  return v >= rangeStart && v <= rangeEnd;
                }
                return v >= rangeStart && v < rangeEnd;
              })
              .count();
          histogram.put(new SensorReportImpl.RangeDouble(rangeStart, rangeEnd, last), count);
        }
      }
    }

    return new SensorReportImpl(
        code,
        startDate,
        endDate,
        total,
        mean,
        variance,
        stdDev,
        minAll,
        maxAll,
        outliers,
        histogram);
  }

}
