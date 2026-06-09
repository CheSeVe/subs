package ru.cheseve.subs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SubsApplication {

    public static void main(String[] args) {
        SpringApplication.run(SubsApplication.class, args);
    }

}
