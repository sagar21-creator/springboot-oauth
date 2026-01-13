package com.syntaxtales.auth.auth_app_backend.services.impl;

import com.syntaxtales.auth.auth_app_backend.dtos.UserDto;
import com.syntaxtales.auth.auth_app_backend.entities.Provider;
import com.syntaxtales.auth.auth_app_backend.entities.User;
import com.syntaxtales.auth.auth_app_backend.exception.ResourceNotFoundException;
import com.syntaxtales.auth.auth_app_backend.helper.UserHelper;
import com.syntaxtales.auth.auth_app_backend.repositories.UserRepository;
import com.syntaxtales.auth.auth_app_backend.services.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {


    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Override
    public UserDto createUser(UserDto userDto) {
        if (userDto.getEmail() ==null || userDto.getEmail().isBlank()){
            throw new IllegalArgumentException("Email is required");
        }
        if (userRepository.existsByEmail(userDto.getEmail())){
            throw new IllegalArgumentException("Emaiul already exist");
        }
        // if you have extra checks __put here__
        User user = modelMapper.map(userDto, User.class);

        user.setProvider(userDto.getProvider()!=null ? userDto.getProvider() : Provider.LOCAL);

        // assign role to new user __for authorization
        //TODO

        User savedUser=userRepository.save(user);
        return modelMapper.map(savedUser, UserDto.class);
    }

    @Override
    public UserDto getUserByEmail(String email) {


        User user = userRepository
                .findByEmail(email)
                .orElseThrow(()-> new ResourceNotFoundException("User not found with email id"));
        return modelMapper.map(user, UserDto.class);
    }

    @Override
    public UserDto updateUser(UserDto userDto, String userID) {
        UUID uId = UserHelper.parseUUID(userID);
        User existinguser = userRepository
                .findById(uId)
                .orElseThrow(()-> new ResourceNotFoundException("User Not found with given id"));
        if(userDto.getName()!=null) existinguser.setName(userDto.getName());
        if(userDto.getImage()!=null) existinguser.setImage(userDto.getImage());
        if(userDto.getName()!=null) existinguser.setName(userDto.getName());
        if(userDto.getPassword()!=null) existinguser.setPassword(userDto.getPassword());
        if(userDto.getProvider()!=null) existinguser.setProvider(userDto.getProvider());
        existinguser.setUpdatedAt(Instant.now());
        User user = userRepository.save(existinguser);
        return modelMapper.map(user, UserDto.class);
    }

    @Override
    public void deleteUser(String userId) {

        UUID uId= UserHelper.parseUUID(userId);
        User user = userRepository.findById(uId).orElseThrow(()-> new ResourceNotFoundException("User Not found"));
        userRepository.delete(user);
    }

    @Override
    public UserDto getUserById(String userId) {

        User user = userRepository.findById(UserHelper.parseUUID(userId)).orElseThrow(()-> new ResourceNotFoundException("User Not found"));
       return modelMapper.map(user, UserDto.class);
    }

    @Transactional
    @Override
    public Iterable<UserDto> getAllUser() {


        return userRepository
                .findAll()
                .stream()
                .map(user -> modelMapper.map(user, UserDto.class))
                .toList();
    }
}
