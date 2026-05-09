package desafio.edu.udb.controllers;

import desafio.edu.udb.models.User;
import desafio.edu.udb.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "user-controller", description = "Gestión de usuarios. Requiere token JWT.")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    @Operation(
        summary = "Listar todos los usuarios",
        description = """
            Retorna la lista completa de usuarios registrados en el sistema.

            **Acceso:** Solo `ROLE_ADMIN`.
            Requiere token JWT con rol de administrador.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de usuarios obtenida correctamente",
            content = @Content(schema = @Schema(implementation = User.class),
                examples = @ExampleObject(value = """
                    [
                      {
                        "idUser": 1,
                        "username": "admin",
                        "firstname": "Admin",
                        "lastname": "Sistema",
                        "age": 30,
                        "role": "ROLE_ADMIN"
                      },
                      {
                        "idUser": 2,
                        "username": "juan123",
                        "firstname": "Juan",
                        "lastname": "Pérez",
                        "age": 25,
                        "role": "ROLE_USER"
                      }
                    ]
                    """))),
        @ApiResponse(responseCode = "401", description = "Token JWT no proporcionado o inválido"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado — se requiere rol ADMIN")
    })
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> findAll() {
        return userService.getAllUsers();
    }

    @Operation(
        summary = "Ver mi perfil",
        description = """
            Retorna los datos del usuario autenticado actualmente (extraído del token JWT).

            **Acceso:** Cualquier usuario autenticado (`ROLE_USER` o `ROLE_ADMIN`).
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Perfil del usuario autenticado",
            content = @Content(schema = @Schema(implementation = User.class),
                examples = @ExampleObject(value = """
                    {
                      "idUser": 2,
                      "username": "juan123",
                      "firstname": "Juan",
                      "lastname": "Pérez",
                      "age": 25,
                      "role": "ROLE_USER"
                    }
                    """))),
        @ApiResponse(responseCode = "401", description = "Token JWT no proporcionado o inválido")
    })
    @GetMapping("/me")
    public User getMyProfile(Authentication authentication) {
        return userService.getUserByUsername(authentication.getName());
    }
}
