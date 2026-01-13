package com.syntaxtales.auth.auth_app_backend.services.impl;

import com.syntaxtales.auth.auth_app_backend.dtos.UserDto;
import com.syntaxtales.auth.auth_app_backend.services.AuthService;
import com.syntaxtales.auth.auth_app_backend.services.UserService;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;
    @Override
    public UserDto registerUser(UserDto userDto) {

        //logic
        //Verify email
        //verify password
        //default roles
        userDto.setPassword(passwordEncoder.encode(userDto.getPassword()));
        return userService.createUser(userDto);
    }
}
