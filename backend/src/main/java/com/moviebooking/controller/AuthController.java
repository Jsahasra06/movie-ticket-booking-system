package com.moviebooking.controller;

import com.moviebooking.dto.*;
import com.moviebooking.entity.User;
import com.moviebooking.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;


//Logic for Controller Base URL 
@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository users;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    public AuthController(UserRepository users){this.users=users;}

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody AuthRequest req) {
        if (users.existsByEmail(req.email())) return ResponseEntity.badRequest().body(Map.of("message","Email already registered"));
        User u=new User(); u.setName(req.name()); u.setEmail(req.email().toLowerCase()); u.setPasswordHash(encoder.encode(req.password()));
        users.save(u);
        return ResponseEntity.ok(Map.of("message","Registration successful","userId",u.getId(),"name",u.getName(),"email",u.getEmail()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        User u=users.findByEmail(req.email().toLowerCase()).orElse(null);
        if(u==null || !encoder.matches(req.password(),u.getPasswordHash()))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message","Invalid email or password"));
        return ResponseEntity.ok(Map.of("message","Login successful","userId",u.getId(),"name",u.getName(),"email",u.getEmail()));
    }
}
