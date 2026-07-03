package rs.ftn.sbz.poker.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "rs.ftn.sbz.poker")
@EntityScan("rs.ftn.sbz.poker.appapi.model")
@EnableJpaRepositories("rs.ftn.sbz.poker.appapi.repository")
public class PokerAdvisorApplication {

    public static void main(String[] args) {
        SpringApplication.run(PokerAdvisorApplication.class, args);
    }
}
