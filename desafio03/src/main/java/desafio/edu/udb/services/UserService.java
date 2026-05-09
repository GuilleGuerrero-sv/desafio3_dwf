package desafio.edu.udb.services;

import desafio.edu.udb.models.User;
import desafio.edu.udb.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    // Para que el Admin vea a todos
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Para ver un perfil específico
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }
}