package com.auth_service.Authservice.Contoller;

import com.auth_service.Authservice.dto.LoginRequest;
import com.auth_service.Authservice.dto.RegisterRequest;
import com.auth_service.Authservice.exception.InvalidRegistrationException;
import com.auth_service.Authservice.service.UserCredintialService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")

public class UserCredintialController {

    private  final  UserCredintialService userCredintialService;
    public UserCredintialController(UserCredintialService userCredintialService) {
        this.userCredintialService = userCredintialService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest registerRequest){
        var user = userCredintialService.saveUser(registerRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(user);

    }
    @PostMapping("/token")
    public ResponseEntity<?> token(@Valid @RequestBody LoginRequest loginRequest){

          var token =  userCredintialService.token(loginRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(token);

    }

    @PostMapping("/validate")
    public ResponseEntity<String> validate(@RequestParam("token") String token) {
        try {
            boolean isValid = userCredintialService.validatetoken(token);
            if (isValid)
                return ResponseEntity.ok("Valid token");
            else return ResponseEntity.status(HttpStatus.FORBIDDEN).body("not valid");

        } catch (Exception e) {
            // This catches signature mismatch or parsing errors
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Invalid token: " + e.getMessage());
        }
    }




}
