package com.weather.report.repositories;

import com.weather.report.model.entities.Sensor;

public class SensorRepository extends CRUDRepository<Sensor, String> {
    public SensorRepository(){
        super(Sensor.class);
    }
}
