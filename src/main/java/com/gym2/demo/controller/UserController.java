package com.gym2.demo.controller;

import java.util.Map;
//import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
// import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
@RequestMapping("/api")
public class UserController {
    //Sirve para que el usuario autenticado pueda consultar su propia información básica (quién soy y qué roles tengo)
    // @GetMapping("/me")
    // public Map<String, Object> me(Authentication auth){
    //     return Map.of(
    //         "username" , auth.getName(),
    //         "roles", auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toList())
    //     );
    // }
    @GetMapping("/hello")
    public Map<String, Object> hello() {
        return Map.of("message", "Hello, secured world!");
    }
    @GetMapping("/hola")
    public String saludar(){
        return "hola";
    }
    // @GetMapping("/me")
    // public ResponseEntity<?> getCurrentUser(Authentication authentication) {
    //     return ResponseEntity.ok(authentication.getPrincipal());
    // }
@GetMapping("/me")
public ResponseEntity<?> me(Authentication authentication) {
    if (authentication == null) {
        return ResponseEntity.status(401).body(Map.of("error", "No autenticado"));
    }

    Object principal = authentication.getPrincipal();

    if (principal instanceof org.springframework.security.core.userdetails.User user) {
        return ResponseEntity.ok(Map.of(
            "username", user.getUsername(),
            "roles", user.getAuthorities().stream()
                          .map(a -> a.getAuthority())
                          .toList()
        ));
    }

    // Si no es UserDetails, devuelvo solo el nombre
    return ResponseEntity.ok(Map.of("principal", principal.toString()));
}

}
