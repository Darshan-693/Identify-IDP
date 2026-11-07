package com.example.identify.Entities;

import com.example.identify.Entities.Keys.AppRedirectId;
import jakarta.persistence.*;

@Entity
public class AppRedirectEntity {

    @EmbeddedId
    private AppRedirectId id;

    @MapsId("appId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "app_id")
    private AppEntity app;

    protected AppRedirectEntity() {}

    public AppRedirectEntity(AppEntity app, String redirectURI) {
        this.app = app;
        this.id = new AppRedirectId(app.getId(), redirectURI);
    }
}
