package com.example.identify.Controllers;

import com.example.identify.Services.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

@RestController
@RequestMapping("/login")
public class LoginController {

    UserService userService;

    LoginController(UserService userService)
    {
        this.userService = userService;
    }


    @PostMapping("")
    ResponseEntity<?> Login(@RequestHeader(value = "Authorization", required = false) String authHeader)
    {
        if(authHeader == null || !authHeader.startsWith("Basic "))
        {
            return unauthorized();
        }

        String email;
        String password;
        try {
            String encoded = authHeader.substring("Basic ".length()).trim();
            String decoded = new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8);

            int colon = decoded.indexOf(':');   // split on the FIRST colon only; passwords may contain ':'
            if (colon < 0) {
                return unauthorized();
            }
            email = decoded.substring(0, colon);
            password = decoded.substring(colon + 1);
        } catch (IllegalArgumentException e) {  // invalid Base64
            return unauthorized();
        }

        if(!userService.isValidUser(email,password))
        {
            return unauthorized();
        }

        return ResponseEntity.status(HttpStatus.OK).body("Authenticated successfully");
    }

    private ResponseEntity<Map<String, String>> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Invalid credentials"));
    }
}
