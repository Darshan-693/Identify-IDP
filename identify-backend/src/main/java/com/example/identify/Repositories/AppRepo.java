package com.example.identify.Repositories;


import com.example.identify.Entities.AppEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppRepo extends JpaRepository<AppEntity,Long> {

    public Optional<AppEntity> findByClientId(String clientId);
}
