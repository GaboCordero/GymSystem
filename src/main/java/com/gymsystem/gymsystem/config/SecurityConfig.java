package com.gymsystem.gymsystem.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/css/**", "/js/**", "/images/**").permitAll()
                        .requestMatchers("/empresa/**").hasRole("SUPERADMIN")
                        .requestMatchers("/usuario/**").hasAnyRole("SUPERADMIN", "ADMIN")
                        .requestMatchers("/producto/**", "/venta/**").hasAnyRole("SUPERADMIN", "ADMIN")
                        .requestMatchers("/notificaciones", "/notificaciones/**").hasRole("CLIENTE")
                        .requestMatchers("/cliente/**").hasRole("ADMIN")
                        .requestMatchers("/asistencia/**", "/dashboard/**").hasRole("ADMIN")
                        .requestMatchers("/plan/**", "/membresia/**", "/pago/**").hasRole("ADMIN")
                        .requestMatchers("/ejercicio/**", "/rutina/**", "/asignacion/**").hasRole("ENTRENADOR")
                        .requestMatchers("/mi-rutina", "/mi-historial").hasRole("CLIENTE")
                        .requestMatchers("/clase/**").hasRole("ADMIN")
                        .requestMatchers("/mis-clases", "/mis-clases/**").hasRole("ENTRENADOR")
                        .requestMatchers("/clases-disponibles", "/mis-reservas", "/reserva/**").hasRole("CLIENTE")
                        .requestMatchers("/contratacion-nutricional/**", "/pago-nutricional/**").hasRole("ADMIN")
                        .requestMatchers("/proveedor/**", "/compra/**", "/alertas-admin/**").hasRole("ADMIN")
                        .requestMatchers("/nutricion/**").hasRole("ENTRENADOR")
                        .requestMatchers("/mi-plan-nutricional").hasRole("CLIENTE")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }
}
