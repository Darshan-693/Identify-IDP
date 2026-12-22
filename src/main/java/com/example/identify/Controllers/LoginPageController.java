package com.example.identify.Controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginPageController {

    // Renders src/main/resources/templates/login.html
    @GetMapping("/login")
    String loginPage() {
        return "login";
    }
}
