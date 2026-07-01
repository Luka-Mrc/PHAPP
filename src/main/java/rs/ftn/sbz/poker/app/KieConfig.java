package rs.ftn.sbz.poker.app;

import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KieConfig {

    @Bean
    KieContainer kieContainer() {
        return KieServices.get().getKieClasspathContainer();
    }
}
