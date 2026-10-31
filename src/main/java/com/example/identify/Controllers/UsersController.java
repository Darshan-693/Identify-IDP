package com.example.identify.Controllers;

import com.example.identify.DTOs.UserDTO;
import com.example.identify.Services.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UsersController {

    UserService userService;

    UsersController(UserService userService)
    {
        this.userService = userService;
    }

    @PostMapping("")
    ResponseEntity<?> CreateUser(@Valid @RequestBody UserDTO user)
    {
        if(userService.doesEmailExists(user.getEmail()))
        {
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("message", "Email already exists."));
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUserFromDTO(user));
    }
}
