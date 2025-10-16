package com.platzi.pizza.web.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
//Control de acceso por roles
@EnableMethodSecurity(securedEnabled = true)//acivamos para usar el Secured("ROLE_ADMIN") de OrderService para que solo los ADMIN puedan usar el getCustomerOrders
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception{
        //LOS ROLES DEBEN ESTAR IGUALITOS QUE EN LA BD (SI ES MINÚSCULA ENTONCES EN MINÚSCULA O SI ES EN MAYÚSCULA ENTONCES EN MAYÚSCULA)
        http
                .csrf().disable()
                .cors().and()
                .authorizeHttpRequests()
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/customers/**").hasAnyRole("ADMIN","CUSTOMER")
                //Lo que venga en GET a /api/el_resto se va a permitir -> un * (no nos deja entrar a /api/pizzas/available
                //se usa 2 para /api/pizzas/available -> ya que es el segundo nivel
                //permitAll -> permite a cualquiera
                .requestMatchers(HttpMethod.GET, "/api/pizzas/**").hasAnyRole("ADMIN", "CUSTOMER")
                //Solo los de rol ADMIN pueden hacer POST
                .requestMatchers(HttpMethod.POST, "/api/pizzas/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT).hasRole("ADMIN")
                //Cualquier método que llegue a través de Orders se necesita el rol de ADMIN
                .requestMatchers("/api/orders/**").hasRole("ADMIN")
                //Deniega todos los métodos PUT que se quieran hacer
                //.requestMatchers(HttpMethod.PUT).denyAll()
                .requestMatchers("/api/orders/random").hasAuthority("random_order")
                .anyRequest()
                .authenticated()
                .and()
                .httpBasic();
        return http.build();
    }


// Ya no usamos esto porque estamos usando los usuarios de la bd, pero SI SE USA EL ENCODER TODAVIA
    //
//    @Bean //Spring va a reconocer que trabajamos con usuarios propios y ya no da una clave por defecto
//    public UserDetailsService memoryUsers(){
//        UserDetails admin = User.builder()
//                .username("admin")
//                .password(passwordEncoder().encode("admin"))
//                .roles("ADMIN")
//                .build();
//
//        UserDetails customer = User.builder()
//                .username("customer")
//                .password(passwordEncoder().encode("customer123"))
//                .roles("CUSTOMER")
//                .build();
//        return new InMemoryUserDetailsManager(admin, customer);
//    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    //password encoder
    @Bean //para ponerlo en el ciclo de vida de Spring
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
