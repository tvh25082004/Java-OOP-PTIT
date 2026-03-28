package com.example.lms.user.repository;

import com.example.lms.core.repository.BaseRepository;
import com.example.lms.user.entity.User;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends BaseRepository<User> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
}
