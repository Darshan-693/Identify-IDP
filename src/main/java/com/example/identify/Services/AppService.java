package com.example.identify.Services;

import com.example.identify.DTOs.AppDTO;
import com.example.identify.Entities.AppEntity;
import com.example.identify.Entities.AppRedirectEntity;
import com.example.identify.Repositories.AppRedirectRepo;
import com.example.identify.Repositories.AppRepo;
import jakarta.transaction.Transactional;
import org.hibernate.id.GUIDGenerator;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Locale;
import java.util.UUID;

@Service
public class AppService {
    AppRepo repo;
    AppRedirectRepo appRedirectRepo;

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
            HashSet<String> set = new HashSet(app.getRedirectURIs());
            for(String redirectURI : set)
            {
                AppRedirectEntity redirectRecord = new AppRedirectEntity(appEntity,redirectURI);
                appRedirectRepo.save(redirectRecord);
            }
        }

        return appEntity;
    }
}
