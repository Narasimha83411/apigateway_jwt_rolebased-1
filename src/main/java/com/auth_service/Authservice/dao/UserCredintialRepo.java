package com.auth_service.Authservice.dao;

import com.auth_service.Authservice.entity.UserCredintial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserCredintialRepo extends JpaRepository<UserCredintial,Long> {
    Optional<UserCredintial> findByUserName(String userName);
}
