package com.restaurantiq.identity;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/auth")
public class AuthController {
 private final AuthService service;public AuthController(AuthService service){this.service=service;}
 @PostMapping("/register") AuthDtos.RegisterResponse register(@Valid @RequestBody AuthDtos.RegisterRequest r){return service.register(r);}
 @PostMapping("/login") AuthDtos.LoginResponse login(@Valid @RequestBody AuthDtos.LoginRequest r){return service.login(r);}
}
