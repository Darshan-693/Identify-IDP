package com.example.identify.Services;

import com.example.identify.Entities.UserEntity;
import com.example.identify.Repositories.UserRepo;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepo repo;

    public AppUserDetailsService(UserRepo repo) {
        this.repo = repo;
    }

    @Override
    public UserDetails loadUserByUsername(@NonNull String email) throws UsernameNotFoundException {
        UserEntity u = repo.findByEmail(email.trim().toLowerCase(Locale.ROOT));

        if(u==null)
        {
            throw new UsernameNotFoundException("User not found");
        }

        return User.withUsername(u.getEmail())
                .password(u.getPassword())
                .roles("USER")
                .build();
    }
}
