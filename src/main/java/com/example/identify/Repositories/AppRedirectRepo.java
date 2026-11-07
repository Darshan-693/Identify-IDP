package com.example.identify.Repositories;

import com.example.identify.Entities.AppRedirectEntity;
import com.example.identify.Entities.Keys.AppRedirectId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AppRedirectRepo extends JpaRepository<AppRedirectEntity, AppRedirectId> {
    @Query("select r.id.redirectURI from AppRedirectEntity r where r.app.clientId = :clientId")
    List<String> findRedirectURIsByClientId(@Param("clientId") String clientId);
}
