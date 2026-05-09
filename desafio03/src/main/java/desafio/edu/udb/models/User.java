package desafio.edu.udb.models;

import desafio.edu.udb.models.enums.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idUser;

    @Column(unique = true, nullable = false)
    private String username;

    private String password; // Se guardará con Hash BCrypt
    private String firstname;
    private String lastname;
    private Integer age;

    @Enumerated(EnumType.STRING)
    private Role role; // ADMIN o USER
}