package com.cekdulu.domain.repository;

import java.util.Optional;

import com.cekdulu.domain.entity.User;

public interface IUserRepository extends IRepository<User, Integer> {
    Optional<User> findByUsername(String username);
}