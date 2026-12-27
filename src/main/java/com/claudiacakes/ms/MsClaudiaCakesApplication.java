package com.claudiacakes.ms;

import com.claudiacakes.ms.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class MsClaudiaCakesApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsClaudiaCakesApplication.class, args);
    }
}
