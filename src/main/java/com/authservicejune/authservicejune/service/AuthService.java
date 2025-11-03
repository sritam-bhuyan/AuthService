package com.authservicejune.authservicejune.service;

import com.authservicejune.authservicejune.dto.APIResponse;
import com.authservicejune.authservicejune.dto.UserDto;
import com.authservicejune.authservicejune.entity.User;
import com.authservicejune.authservicejune.repository.UserRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public APIResponse<String> register(UserDto dto){
        APIResponse<String> response = new APIResponse<>();
        if(userRepository.existsByUsername(dto.getUsername())){
            response.setMessage("Error");
            response.setData("Username exist");
            response.setStatus(500);
            return response;
        }
        if(userRepository.existsByEmail(dto.getEmail())){
            response.setMessage("Error");
            response.setData("Email already exist");
            response.setStatus(500);
            return response;
        }
        User user = new User();
        BeanUtils.copyProperties(dto,user);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        userRepository.save(user);
        response.setMessage("Welcome");
        response.setData("User created");
        response.setStatus(201);
        return response;
    }
}
