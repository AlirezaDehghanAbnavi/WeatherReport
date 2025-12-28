package com.weather.report.repositories;

import com.weather.report.model.entities.Network;

public class NetworkRepository extends CRUDRepository<Network, String> {

    public NetworkRepository() {
        super(Network.class);
    }
}
