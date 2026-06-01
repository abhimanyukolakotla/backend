package com.spotify.automation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SpotifyAutomationApplication {
    public static void main(String[] args) {
        SpringApplication.run(SpotifyAutomationApplication.class, args);
    }
}
