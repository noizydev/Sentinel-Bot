package id.gobot.sentinel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SentinelBotApplication {
    public static void main(String[] args) {
        SpringApplication.run(SentinelBotApplication.class, args);
    }
}
