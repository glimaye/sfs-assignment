package com.sfs.interview.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "sfs")
public class PlantsProperties {
    private List<Plant> plants;

    @lombok.Data
    public static class Plant {
        private String id;
        private String name;
        private String location;
    }
}
