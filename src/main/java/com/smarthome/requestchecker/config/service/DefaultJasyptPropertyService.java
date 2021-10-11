package com.smarthome.requestchecker.config.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class DefaultJasyptPropertyService implements JasyptPropertyService {

    @Value("${encrypted.property}")
    private String property;

    @Override
    public String getProperty() {
        return property;
    }
}
