package desafio.edu.udb.controllers;

import desafio.edu.udb.dto.AuthResponse;
import desafio.edu.udb.dto.LoginRequest;
import desafio.edu.udb.models.User;
import desafio.edu.udb.models.enums.Role;
import desafio.edu.udb.repositories.UserRepository;
import desafio.edu.udb.security.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "auth-controller", description = "Registro e inicio de sesión de usuarios. No requiere token JWT.")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    @Operation(
        summary = "Registrar nuevo usuario",
        description = """
            Crea una cuenta de usuario nueva con rol **ROLE_USER** por defecto.
            No requiere autenticación.

            **Campos requeridos:** username, password, firstname, lastname, age.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuario registrado exitosamente",
            content = @Content(schema = @Schema(implementation = User.class),
                examples = @ExampleObject(value = """
                    {
                      "idUser": 3,
                      "username": "juan123",
                      "firstname": "Juan",
                      "lastname": "Pérez",
                      "age": 25,
                      "role": "ROLE_USER"
                    }
                    """))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o username ya existe",
            content = @Content(examples = @ExampleObject(value = """
                    { "message": "Username already taken" }
                    """)))
    })
    @PostMapping("/register")
    public User register(@Valid @RequestBody User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getRole() == null) user.setRole(Role.ROLE_USER);
        return userRepository.save(user);
    }

    @Operation(
        summary = "Iniciar sesión",
        description = """
            Autentica al usuario con username y contraseña.
            Retorna un **token JWT** válido por 24 horas que debe incluirse en
            el header `Authorization: Bearer <token>` en todas las peticiones protegidas.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Login exitoso — retorna token JWT",
            content = @Content(schema = @Schema(implementation = AuthResponse.class),
                examples = @ExampleObject(value = """
                    {
                      "token": "eyJhbGciOiJIUzI1NiJ9...",
                      "username": "juan123",
                      "role": "ROLE_USER"
                    }
                    """))),
        @ApiResponse(responseCode = "403", description = "Credenciales incorrectas",
            content = @Content(examples = @ExampleObject(value = """
                    { "message": "Bad credentials" }
                    """)))
    })
    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        User user = userRepository.findByUsername(request.getUsername()).orElseThrow();
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
        return new AuthResponse(token, user.getUsername(), user.getRole().name());
    }
}
