package com.auth_service.Authservice.service;

import com.auth_service.Authservice.dao.UserCredintialRepo;
import com.auth_service.Authservice.dto.LoginRequest;
import com.auth_service.Authservice.dto.RegisterRequest;
import com.auth_service.Authservice.entity.UserCredintial;
import com.auth_service.Authservice.exception.InvalidRegistrationException;
import com.auth_service.Authservice.exception.UserAlreadyExistsException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service

public class UserCredintialService {



    private final UserCredintialRepo userCredintialRepo;
   private  final PasswordEncoder passwordEncoder;
   private final Jwtservice jwtservice;
   private final AuthenticationManager authenticationManager;
   private final UserDetailsService userDetailsService;
    public UserCredintialService(UserCredintialRepo userCredintialRepo, PasswordEncoder passwordEncoder, Jwtservice jwtservice, AuthenticationManager authenticationManager, UserDetailsService userDetailsService) {
        this.userCredintialRepo = userCredintialRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtservice = jwtservice;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
    }


@Transactional
   public UserCredintial saveUser(@Valid RegisterRequest registerRequest) throws UserAlreadyExistsException{
       userCredintialRepo.findByUserName(registerRequest.userName()).ifPresent((existingUser)->{throw new UserAlreadyExistsException("Existing User Please Login");});


      UserCredintial user = new UserCredintial();
      user.setUserName(registerRequest.userName().toLowerCase());
      user.setFullName(registerRequest.fullName());
      user.setRole(registerRequest.role());
      user.setPassword(passwordEncoder.encode(registerRequest.password()));

      userCredintialRepo.save(user);
      return user;
   }

   public String token(LoginRequest loginRequest){
     Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.userName(),loginRequest.password()));

   if(authentication.isAuthenticated()){

       UserCredintial user = userCredintialRepo.findByUserName(loginRequest.userName())
               .orElseThrow(() -> new RuntimeException("User not found"));

       // Generate JWT with username and role
       String token = jwtservice.generateToken(user.getUserName(),user.getRole().name());



      return token;
  }
  else{
   throw new BadCredentialsException("user name and password not correct");
  }

   }
    public boolean validatetoken(String token){
       var userName = jwtservice.extractUserName(token);
       var userDetails=userDetailsService.loadUserByUsername(userName);

        return jwtservice.validateToken(token, userDetails);
    }
}
