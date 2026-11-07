package com.example.identify.Repositories;

import com.example.identify.Entities.AppRedirectEntity;
import com.example.identify.Entities.Keys.AppRedirectId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppRedirectRepo extends JpaRepository<AppRedirectEntity, AppRedirectId> {
}
