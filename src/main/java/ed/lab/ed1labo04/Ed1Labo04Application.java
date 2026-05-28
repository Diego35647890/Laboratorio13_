package ed.lab.ed1labo04;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"ed.lab.ed1labo04", "Controller", "Service", "Repository"})
@EntityScan("Entity")
@EnableJpaRepositories("Repository")
public class Ed1Labo04Application {

    public static void main(String[] args) {
        SpringApplication.run(Ed1Labo04Application.class, args);
    }

}
