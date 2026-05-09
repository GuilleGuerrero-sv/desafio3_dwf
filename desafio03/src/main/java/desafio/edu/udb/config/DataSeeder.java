package desafio.edu.udb.config;

import desafio.edu.udb.models.User;
import desafio.edu.udb.models.enums.Role;
import desafio.edu.udb.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Solo creamos el admin si no existe ya en la base
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = User.builder()
                    .username("admin")
                    .firstname("Administrador")
                    .lastname(null)
                    .age(20)
                    .password(passwordEncoder.encode("7HbF2C4s6@kl")) // La clave que pediste
                    .role(Role.ROLE_ADMIN)
                    .build();

            userRepository.save(admin);
            System.out.println(">>> Usuario administrador creado exitosamente.");
        }
    }
}