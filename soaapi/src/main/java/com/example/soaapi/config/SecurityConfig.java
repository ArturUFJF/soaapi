package com.example.soaapi.config;

import com.example.soaapi.security.JwtAuthFilter;
import com.example.soaapi.security.JwtService;
import com.example.soaapi.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UsuarioService usuarioService;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public JwtAuthFilter jwtFilter() {
        return new JwtAuthFilter(jwtService, usuarioService);
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(usuarioService);

        authProvider.setPasswordEncoder(passwordEncoder);

        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("*"));                               // qualquer origem (suficiente p/ Swagger/Postman)
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));                               // libera Authorization, Content-Type, etc.
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Libera o "preflight" do navegador (CORS) - OPTIONS nunca leva token
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Permite Login e Autenticação
                        .requestMatchers("/api/v1/usuarios/auth").permitAll()

                        // Permite que novos usuários se cadastrem sem precisar estar logados
                        .requestMatchers(HttpMethod.POST, "/api/v1/usuarios").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/estudantes").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/docentes").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/contratantes").permitAll()

                        // RF02 - Listagem de universidades é pública, mas a CRIAÇÃO é só do Admin!
                        .requestMatchers(HttpMethod.GET, "/api/v1/universidades").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/universidades").hasRole("ADMIN_GERAL")

                        // Rotas exclusivas de Administradores
                        .requestMatchers(HttpMethod.POST, "/api/v1/admins").hasRole("ADMIN_GERAL")
                        .requestMatchers("/api/v1/admins/**").hasRole("ADMIN_GERAL")

                        // Vagas de Mercado: Contratantes ou Admin Geral
                        .requestMatchers(HttpMethod.POST, "/api/v1/vagas-mercado").hasAnyRole("CONTRATANTE", "ADMIN_GERAL")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/vagas-mercado/**").hasAnyRole("CONTRATANTE", "ADMIN_GERAL")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/vagas-mercado/**").hasAnyRole("CONTRATANTE", "ADMIN_GERAL")

                        // Vagas Acadêmicas: Docentes ou Admin Geral
                        .requestMatchers(HttpMethod.POST, "/api/v1/vagas-academicas").hasAnyRole("DOCENTE", "ADMIN_GERAL")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/vagas-academicas/**").hasAnyRole("DOCENTE", "ADMIN_GERAL")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/vagas-academicas/**").hasAnyRole("DOCENTE", "ADMIN_GERAL")

                        // Candidaturas: Estudantes ou Admin Geral
                        .requestMatchers(HttpMethod.POST, "/api/v1/candidaturas").hasAnyRole("ESTUDANTE", "ADMIN_GERAL")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/candidaturas/**").hasAnyRole("ESTUDANTE", "ADMIN_GERAL")

                        // Universidades: Apenas Admin cria, edita e exclui
                        .requestMatchers(HttpMethod.PUT, "/api/v1/universidades/**").hasRole("ADMIN_GERAL")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/universidades/**").hasRole("ADMIN_GERAL")

                        // Categorias e Competências: Leitura pública, mas modificações apenas pelo Admin
                        .requestMatchers(HttpMethod.GET, "/api/v1/categorias").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/categorias").hasRole("ADMIN_GERAL")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/categorias/**").hasRole("ADMIN_GERAL")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/categorias/**").hasRole("ADMIN_GERAL")

                        .requestMatchers(HttpMethod.GET, "/api/v1/competencias").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/competencias").hasRole("ADMIN_GERAL")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/competencias/**").hasRole("ADMIN_GERAL")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/competencias/**").hasRole("ADMIN_GERAL")

                        // Qualquer outra requisição exige estar logado
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring().requestMatchers(
                "/v2/api-docs",
                "/v3/api-docs/**",
                "/configuration/ui",
                "/swagger-resources/**",
                "/configuration/security",
                "/swagger-ui.html",
                "/swagger-ui/**",
                "/webjars/**"
        );
    }
}