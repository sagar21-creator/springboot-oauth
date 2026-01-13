package com.syntaxtales.auth.auth_app_backend.services;

import com.syntaxtales.auth.auth_app_backend.dtos.UserDto;

import java.util.UUID;

public interface UserService {
    //create User
    UserDto createUser(UserDto userDto);


    //get user by email
    UserDto getUserByEmail(String Email);

    //update user
    UserDto updateUser(UserDto userDto, String userID);


    //delete the user
    void deleteUser(String userId);

    //get user by id
    UserDto getUserById(String userId);


    //get all user

    Iterable<UserDto> getAllUser();

}
