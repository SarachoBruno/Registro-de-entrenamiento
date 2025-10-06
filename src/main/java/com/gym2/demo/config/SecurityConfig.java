package com.gym2.demo.config;
import java.util.Arrays;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.gym2.demo.security.JwtAuthenticationFilter;
@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UserDetailsService userDetailsService;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,@Lazy UserDetailsService userDetailsService){
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.userDetailsService = userDetailsService;
    }
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
        http
            .cors(c -> c.configurationSource(corsConfigurationSource())) //habilita el cors, es una especificación que permite a los navegadores autorizar solicitudes de un origen (dominio, esquema o puerto) diferente a la del recurso solicitado, mediante el uso de cabeceras HTTP
            .csrf(csrf -> csrf.disable()) //Deshabilita CSRF porque usamos JWT (sin sesiones) Falsificación de Solicitud entre Sitios) es una protección de seguridad contra ataques que engañan a un navegador para que ejecute acciones no deseadas en un sitio web auténticado. Spring Security lo implementa por defecto mediante tokens, pero puede ser personalizado o deshabilitado si es necesario
            .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) //Le dice a Spring Security: "No guardes nada en sesión, todo debe validarse en cada request con el token JWT".
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/**", "/").permitAll()
                .requestMatchers("/css/**", "/script/**","/registro" , "/favicon.ico").permitAll()
                .requestMatchers("/api/**").authenticated()
                .anyRequest().authenticated()
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class); //Agrega tu filtro JWT antes del filtro estándar de login
        return http.build();
    }
    // @Bean
    // public AuthenticationProvider authenticationProvider(){ //Es una interfaz de Spring Security que sabe cómo validar credenciales de usuario (usuario + contraseña) y devolver un objeto Authentication válido.
    //     DaoAuthenticationProvider provider = new DaoAuthenticationProvider(); //Consulta un UserDetailsService para cargar al usuario desde la base de datos (o cualquier otra fuente de datos). 
    //     provider.setUserDetailsService(userDetailsService); //Verifica la contraseña comparándola con la almacenada (usando un PasswordEncoder).
    //     provider.setPasswordEncoder(passwordEncoder());
    //     return provider;
    // }
    @Bean
    @SuppressWarnings("deprecation")
    public AuthenticationProvider authenticationProvider(){
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
            provider.setUserDetailsService(userDetailsService);
            provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(){
        CorsConfiguration configuration = new CorsConfiguration(); //Crea un objeto donde definimos las reglas de Cross-Origin Resource Sharing.
        configuration.setAllowedOrigins(List.of("*")); //Permite peticiones desde cualquier origen Esto en producción puede ser riesgoso, normalmente se limita a los dominios de tu frontend
        configuration.setAllowedMethods(Arrays.asList("GET","POST","PUT","DELETE","OPTIONS")); //Especifica qué métodos HTTP se aceptan en las peticiones cross-origin
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(false); //Indica si se permiten cookies o credenciales (Authorization header con cookies/sesiones). Está en false porque probablemente estás trabajando con JWT (que se manda en el header, no en cookies)
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
