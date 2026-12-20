package com.example.identify.Controllers;

import com.example.identify.DTOs.AppDTO;
import com.example.identify.Entities.AppEntity;
import com.example.identify.Models.ClientApp;
import com.example.identify.Services.AppService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/app")
public class AppController {
    AppService appService;

    AppController(AppService appService)
    {
        this.appService = appService;
    }

    @PostMapping("")
    AppEntity createApp(@Valid @RequestBody AppDTO appDTO)
    {
        return appService.createApp(appDTO);
    }

    @GetMapping("/{clientId}")
    ClientApp getApp(@PathVariable String clientId)
    {
        return appService.getApp(clientId);
    }
}
