package com.example.identify.Entities.Keys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@Getter
@NoArgsConstructor
@EqualsAndHashCode
public class AppRedirectId implements Serializable {

    @Column(name = "app_id")
    private Long appId;

    @Column(name = "redirect_uri", length = 2048)
    private String redirectURI;

    public AppRedirectId(Long Id, String redirectURI)
    {
        this.appId = Id;
        this.redirectURI = redirectURI;
    }
}