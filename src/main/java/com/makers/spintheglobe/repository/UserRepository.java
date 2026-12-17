package com.makers.spintheglobe.repository;

import com.makers.spintheglobe.model.User;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface UserRepository extends CrudRepository<User, Long> {
    Optional<User> findUserByUsername(String username);
    Optional<User> findByZitadelSub(String zitadelSub);
}
