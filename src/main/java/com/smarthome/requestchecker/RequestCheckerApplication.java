package com.smarthome.requestchecker;

import com.smarthome.requestchecker.config.SecurityConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import({
        SecurityConfig.class
})
public class RequestCheckerApplication {

    public static void main(String[] args) {
        SpringApplication.run(RequestCheckerApplication.class, args);
    }

}
