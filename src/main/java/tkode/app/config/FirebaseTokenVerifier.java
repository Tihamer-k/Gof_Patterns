package tkode.app.config;

import tkode.app.domain.AuthenticatedUser;

import java.util.Optional;

public interface FirebaseTokenVerifier {
    Optional<AuthenticatedUser> verify(String idToken);
}
