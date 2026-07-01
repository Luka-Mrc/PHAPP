package rs.ftn.sbz.poker.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "rs.ftn.sbz.poker")
public class PokerAdvisorApplication {

    public static void main(String[] args) {
        SpringApplication.run(PokerAdvisorApplication.class, args);
    }
}
