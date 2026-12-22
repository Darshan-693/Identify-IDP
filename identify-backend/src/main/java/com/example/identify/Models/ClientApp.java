package com.example.identify.Models;

import com.example.identify.Entities.AppEntity;
import com.example.identify.Enums.AppType;
import lombok.Data;

import java.util.List;

@Data
public class ClientApp {
    String clientId;
    String clientName;
    AppType type;
    Boolean isEnabled;
    List<String> redirectURIs;

    public ClientApp(AppEntity app, List<String> redirectURIs)
    {
        this.clientId=app.getClientId();
        this.clientName=app.getName();
        this.type = app.getType();
        this.isEnabled = app.isEnabled();
        this.redirectURIs= redirectURIs;
    }
}
