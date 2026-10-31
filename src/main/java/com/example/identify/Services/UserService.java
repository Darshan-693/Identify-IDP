package com.example.identify.Services;

import com.example.identify.DTOs.UserDTO;
import com.example.identify.Entities.UserEntity;
import com.example.identify.Repositories.UserRepo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class UserService {

    PasswordEncoder passwordEncoder;
    UserRepo userRepo;

    UserService(PasswordEncoder passwordEncoder, UserRepo userRepo)
    {
        this.passwordEncoder = passwordEncoder;
        this.userRepo = userRepo;
    }

    public boolean isValidUser(String email,String password)
    {
        UserEntity user = userRepo.findByEmail(normalizeEmail(email));
        if(user==null)
        {
            return false;
        }

        return passwordEncoder.matches(password,user.getPassword());
    }

    String normalizeEmail(String email)
    {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public boolean doesEmailExists(String email)
    {
        return userRepo.findByEmail(normalizeEmail(email)) != null;
    }

    String hashPassword(String password)
    {
        return passwordEncoder.encode(password);
    }

    public Long createUserFromDTO(UserDTO user)
    {
        UserEntity userEntity = new UserEntity();
        userEntity.setEmail(normalizeEmail(user.getEmail()));
        userEntity.setPassword((hashPassword(user.getPassword())));
        userEntity.setFirstName(user.getFirstName());
        userEntity.setLastName(user.getLastName());

        userEntity = userRepo.save(userEntity);

        return userEntity.getId();
    }
}
