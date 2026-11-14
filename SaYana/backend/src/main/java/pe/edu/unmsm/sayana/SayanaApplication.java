package pe.edu.unmsm.sayana;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SayanaApplication {

    public static void main(String[] args) {
        SpringApplication.run(SayanaApplication.class, args);
    }
}
