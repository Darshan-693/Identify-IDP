package com.example.identify.Repositories;

import com.example.identify.Entities.AppEntity;
import com.example.identify.Enums.AppType;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class DbRegisteredClientRepository implements RegisteredClientRepository {
    private final AppRepo appRepo;
    private final AppRedirectRepo redirectRepo;

    public DbRegisteredClientRepository(AppRepo appRepo, AppRedirectRepo redirectRepo) {
        this.appRepo = appRepo;
        this.redirectRepo = redirectRepo;
    }


    @Override
    public void save(RegisteredClient registeredClient) {
        // Apps are registered through /app/register, not by the authorization server.
        throw new UnsupportedOperationException("Use the app registration endpoint");
    }

    @Override
    @Transactional(readOnly = true)
    public RegisteredClient findById(String id) {
        try {
            return appRepo.findById(Long.valueOf(id)).map(this::toRegisteredClient).orElse(null);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public RegisteredClient findByClientId(String clientId) {
        return appRepo.findByClientId(clientId).map(this::toRegisteredClient).orElse(null);
    }

    private RegisteredClient toRegisteredClient(AppEntity app) {
        if (!app.isEnabled() || app.getType() != AppType.PUBLIC) {
            return null;
        }

        List<String> redirectUris = redirectRepo.findRedirectURIsByClientId(app.getClientId());
        if (redirectUris.isEmpty()) return null;   // the builder throws if there are none

        return RegisteredClient.withId(String.valueOf(app.getId()))
                .clientId(app.getClientId())
                .clientName(app.getName())
                // 3. Public client: no secret
                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                // 4. Authorization Code only (no refresh_token, client_credentials, etc.)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUris(uris -> uris.addAll(redirectUris))
                // 6. Initial OIDC scopes
                .scopes(s -> s.addAll(List.of(OidcScopes.OPENID, OidcScopes.PROFILE, OidcScopes.EMAIL)))
                // 5. PKCE mandatory
                .clientSettings(ClientSettings.builder()
                        .requireProofKey(true)
                        .requireAuthorizationConsent(true)   // set false if you don't want a consent screen yet
                        .build())
                .build();
    }
}

