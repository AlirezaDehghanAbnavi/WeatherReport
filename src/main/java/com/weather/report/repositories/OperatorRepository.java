package com.weather.report.repositories;

import com.weather.report.model.entities.Operator;

public class OperatorRepository extends CRUDRepository<Operator, String> {

    public OperatorRepository() {
        super(Operator.class);
    }
}