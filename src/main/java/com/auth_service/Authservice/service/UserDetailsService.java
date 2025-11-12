package com.auth_service.Authservice.service;

import com.auth_service.Authservice.dao.UserCredintialRepo;
import com.auth_service.Authservice.entity.UserCredintial;
import com.auth_service.Authservice.entity.UserPrincipal;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsService implements org.springframework.security.core.userdetails.UserDetailsService {
    private final UserCredintialRepo userCredintialRepo;
    public UserDetailsService(UserCredintialRepo userCredintialRepo) {

        this.userCredintialRepo = userCredintialRepo;
    }





   @Transactional
   @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
         UserCredintial user = userCredintialRepo.findByUserName(username).orElseThrow(()->new UsernameNotFoundException("User Name Not Founf for this :"+username));
        return new UserPrincipal(user);
    }
}
