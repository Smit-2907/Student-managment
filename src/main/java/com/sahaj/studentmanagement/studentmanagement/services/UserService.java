package com.sahaj.studentmanagement.studentmanagement.services;

import com.sahaj.studentmanagement.studentmanagement.entity.User;

public interface UserService {

    User saveUser(User user);
    boolean existsByEmail(String email);
}