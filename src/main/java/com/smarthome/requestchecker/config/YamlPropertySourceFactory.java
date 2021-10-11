package com.smarthome.requestchecker.config;

import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.env.PropertiesPropertySource;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.support.DefaultPropertySourceFactory;
import org.springframework.core.io.support.EncodedResource;

import java.io.IOException;
import java.util.Objects;
import java.util.Properties;

public class YamlPropertySourceFactory extends DefaultPropertySourceFactory {

    @Override
    public PropertySource<?> createPropertySource(String name, EncodedResource resource) throws IOException {

        YamlPropertiesFactoryBean factoryBean = new YamlPropertiesFactoryBean();
        factoryBean.setResources(resource.getResource());

        final Properties properties = factoryBean.getObject();
        Objects.requireNonNull(properties, "Property object must not be null!");

        final String filename = resource.getResource().getFilename();
        Objects.requireNonNull(filename, "Filename must not be null!");

        return new PropertiesPropertySource(filename, properties);
    }
}
