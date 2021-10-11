package com.smarthome.requestchecker.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Objects;

@Configuration
@Import({JasyptConfig.class})
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Configuration for authentication with swagger ui
     */
    @Configuration
    public static class SwaggerSecurityConfigurationAdapter extends WebSecurityConfigurerAdapter {

        private static final String ROLE_REQUEST_CHECKER = "REQUEST_CHECKER";

        @Value("${requestchecker.user}")
        private String swaggerUser;

        @Value("${encrypted.property}")
        private String secret;


        @Override
        protected void configure(HttpSecurity http) throws Exception {
            super.configure(http);
        }

        @Override
        protected void configure(AuthenticationManagerBuilder auth) throws Exception {
            Objects.requireNonNull(swaggerUser, "Property smthhy.user is not set!");
            Objects.requireNonNull(secret, "Property encrypted.property is not set!");

            PasswordEncoder passwordEncoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
            auth.inMemoryAuthentication()
                    .withUser(swaggerUser)
                    .password(passwordEncoder.encode(secret))
                    .roles(ROLE_REQUEST_CHECKER);
        }
    }
}
