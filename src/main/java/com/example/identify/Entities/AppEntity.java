package com.example.identify.Entities;

import com.example.identify.DTOs.AppDTO;
import com.example.identify.Enums.AppType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import org.hibernate.validator.constraints.URL;

import java.util.List;

@Entity
@Getter
public class AppEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "client_id", nullable = false, unique = true)
    private String clientId;

    @Column(nullable = false)
    @NotEmpty
    private String name;

    private boolean enabled;

    @Enumerated(EnumType.STRING)
    private AppType type;

    protected AppEntity() {}

    public AppEntity(String name, String clientId, boolean enabled, AppType type) {
        this.name = name;
        this.clientId = clientId;
        this.enabled = enabled;
        this.type = type;
    }
}
