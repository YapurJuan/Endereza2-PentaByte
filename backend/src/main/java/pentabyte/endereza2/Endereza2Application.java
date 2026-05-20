package pentabyte.endereza2;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class Endereza2Application {

	public static void main(String[] args) {
		SpringApplication.run(Endereza2Application.class, args);
	}
	@Bean
    CommandLineRunner generarClaveAdmin(PasswordEncoder encoder) {
        return args -> {
            System.out.println("=========================================");
            System.out.println("TU HASH PARA SQL ES:");
            System.out.println(encoder.encode("adminPassword123"));
            System.out.println("=========================================");
        };
	}
}
