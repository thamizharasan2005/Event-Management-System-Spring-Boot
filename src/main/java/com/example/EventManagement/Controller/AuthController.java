package com.example.EventManagement.Controller;

import com.example.EventManagement.Model.User;
import com.example.EventManagement.Payload.LoginResponse;
import com.example.EventManagement.Security.JwtUtils;
import com.example.EventManagement.Security.UserDetailsServiceImpl;
import com.example.EventManagement.Service.UserService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    UserDetailsServiceImpl userDetailsService;

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    JwtUtils jwtUtils;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user){
        try {
            return new ResponseEntity<>(userService.addUser(user), HttpStatus.CREATED);
        }
        catch (Exception e){
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(@RequestBody User user){
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            user.getEmail(),
                            user.getPassword()
                    )
            );
        }
        catch (Exception e){
            throw new EntityNotFoundException("Error: "+e.getMessage());
        }

        UserDetails userDetails=userDetailsService
                .loadUserByUsername(user.getEmail());

        String jwtToken= jwtUtils.generateToken(userDetails);
        return ResponseEntity.ok(new LoginResponse(jwtToken));
    }

}
