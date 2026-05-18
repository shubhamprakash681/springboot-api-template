package com.shubhamp.rest_api_template.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shubhamp.rest_api_template.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

}
