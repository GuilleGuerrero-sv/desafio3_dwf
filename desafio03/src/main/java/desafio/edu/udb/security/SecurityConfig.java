package desafio.edu.udb.security;

import desafio.edu.udb.models.User;
import desafio.edu.udb.repositories.UserRepository;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Permite usar @PreAuthorize en los controladores
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. Deshabilitamos CSRF porque usaremos JWT (Stateless)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                .csrf(AbstractHttpConfigurer::disable)

                // 2. Configuración de rutas (Ajustamos para incluir /oauth2/** como público)
                .authorizeHttpRequests(auth -> auth
                        // Rutas públicas: Registro, Login, OAuth2 y Swagger
                        .requestMatchers("/api/auth/**", "/oauth2/**", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/error").permitAll()

                        // Permitir todas las rutas de Swagger de forma pública
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/api-docs/**",
                                "/swagger-resources/**",
                                "/webjars/**"
                        ).permitAll()

                        // Paginación y visualización de eventos: Permitido para USER y ADMIN
                        .requestMatchers(HttpMethod.GET, "/api/events/**").hasAnyRole("USER", "ADMIN")

                        // Gestión de eventos (Crear, Editar, Borrar): SOLO ADMIN
                        .requestMatchers(HttpMethod.POST, "/api/events/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/events/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/events/**").hasRole("ADMIN")

                        // Reservas: Cualquier usuario autenticado
                        .requestMatchers("/api/bookings/**").authenticated()

                        // Cualquier otra petición requiere autenticación
                        .anyRequest().authenticated()
                )

                // 3. Configuración de Sesión: STATELESS (No guarda cookies, usa Tokens)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // --- AQUÍ ESTÁ EL CAMBIO MODERNO ---
                .exceptionHandling(exceptions -> exceptions
                        // 1. MANEJO DE 401 (Para cualquier ruta de la API sin token válido)
                        .defaultAuthenticationEntryPointFor(
                                (request, response, authException) -> {
                                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                                    response.setContentType("application/json");
                                    response.getWriter().write("{\"error\": \"Unauthorized\", \"message\": \"Token JWT faltante o invalido.\"}");
                                },
                                // Validación funcional de la URI sin clases deprecadas
                                request -> request.getRequestURI().startsWith("/api")
                        )

                        // 2. MANEJO DE 403 (Para usuarios autenticados pero sin el rol o privilegios necesarios)
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType("application/json");
                            response.getWriter().write("{\"error\": \"Forbidden\", \"message\": \"No tienes los privilegios necesarios para acceder a este recurso.\"}");
                        })
                )

                // 4. NUEVA CONFIGURACIÓN DE OAUTH2 CON GITHUB
                .oauth2Login(oauth2 -> oauth2
                        .successHandler((request, response, authentication) -> {
                            OAuth2User userGit = (OAuth2User) authentication.getPrincipal();

                            // Extraemos el username de GitHub (login) y el nombre real
                            String username = userGit.getAttribute("login");
                            String name = userGit.getAttribute("name");

                            // Buscamos en la DB; si no existe, lo registramos automáticamente
                            User user = userRepository.findByUsername(username).orElseGet(() -> {
                                User newUser = new User();
                                newUser.setUsername(username);
                                newUser.setFirstname(name != null ? name : username);
                                newUser.setRole(desafio.edu.udb.models.enums.Role.ROLE_USER);
                                newUser.setPassword(""); // Sin contraseña local por ser OAuth
                                return userRepository.save(newUser);
                            });

                            // Generamos el token de nuestra app
                            String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());

                            // Redirigimos al frontend pasándole las credenciales por la URL
                            response.sendRedirect("http://127.0.0.1:5500/web/dashboard.html?token=" + token +
                                    "&username=" + user.getUsername() +
                                    "&role=" + user.getRole().name());
                        })
                )

                // 5. Proveedor de autenticación y nuestro filtro JWT
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // Permitimos el origen de Live Server (puedes añadir "http://localhost:5500" también)
        configuration.setAllowedOrigins(Arrays.asList("http://127.0.0.1:5500", "http://localhost:5500", "http://127.0.0.1:5501"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Accept", "x-requested-with"));
        configuration.setAllowCredentials(true); // Permitir cookies/credenciales si fuesen necesarias

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}