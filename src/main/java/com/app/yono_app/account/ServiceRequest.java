package com.app.yono_app.account;

import jakarta.validation.constraints.NotNull;

public class ServiceRequest {

    @NotNull
    private ServiceType serviceType;

    public ServiceType getServiceType() {
        return serviceType;
    }

    public void setServiceType(ServiceType serviceType) {
        this.serviceType = serviceType;
    }
}

