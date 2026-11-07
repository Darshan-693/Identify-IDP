package com.example.identify.Repositories;


import com.example.identify.Entities.AppEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppRepo extends JpaRepository<AppEntity,String> {

    public AppEntity findByClientId(String clientId);
}
