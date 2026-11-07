package com.example.identify.Services;

import com.example.identify.DTOs.AppDTO;
import com.example.identify.Entities.AppEntity;
import com.example.identify.Entities.AppRedirectEntity;
import com.example.identify.Models.ClientApp;
import com.example.identify.Repositories.AppRedirectRepo;
import com.example.identify.Repositories.AppRepo;
import jakarta.transaction.Transactional;
import org.hibernate.id.GUIDGenerator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;

@Service
public class AppService {
    AppRepo repo;
    AppRedirectRepo appRedirectRepo;

    private static final Set<String> LOCAL_HOSTS = Set.of("localhost", "127.0.0.1", "[::1]");

    AppService(AppRepo repo,AppRedirectRepo appRedirectRepo)
    {
        this.repo = repo;
        this.appRedirectRepo = appRedirectRepo;
    }

    @Transactional
    public AppEntity createApp(AppDTO app)
    {
        AppEntity appEntity = new AppEntity(app.getName(), UUID.randomUUID().toString(),true,app.getType());

        appEntity = repo.save(appEntity);
        if(app.getRedirectURIs() != null)
        {
            Set<String> set = new HashSet<>(app.getRedirectURIs());
            for(String redirectURI : set)
            {
                if(!validateRedirectURI(redirectURI))
                {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid redirect URI: " + redirectURI);
                }
                AppRedirectEntity redirectRecord = new AppRedirectEntity(appEntity,redirectURI);
                appRedirectRepo.save(redirectRecord);
            }
        }

        return appEntity;
    }

    public ClientApp getApp(String clientId)
    {
        AppEntity appEntity = repo.findByClientId(clientId);
        if(appEntity == null)
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No Client App exists for the provide clientId");
        }
        List<String> registeredURIs = appRedirectRepo.findRedirectURIsByClientId(clientId);
        return new ClientApp(appEntity, registeredURIs);
    }


    boolean validateRedirectURI(String uri) {
        if (uri == null || uri.isBlank() || uri.length() > 2048) return false;

        if (uri.contains("*")) return false;

        URI u;
        try {
            u = new URI(uri);
        } catch (URISyntaxException e) {
            return false;
        }

        String scheme = u.getScheme();
        String host = u.getHost();

        if (scheme == null || host == null) return false;
        if (u.getRawUserInfo() != null) return false;
        if (u.getRawFragment() != null) return false;

        scheme = scheme.toLowerCase(Locale.ROOT);
        host = host.toLowerCase(Locale.ROOT);

        if (scheme.equals("https")) return true;

        return scheme.equals("http") && LOCAL_HOSTS.contains(host);
    }

}
