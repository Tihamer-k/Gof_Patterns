package tkode.app.config;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tkode.app.domain.AuthenticatedUser;

import java.util.Optional;

public class FirebaseAdminTokenVerifier implements FirebaseTokenVerifier {

    private static final Logger log = LoggerFactory.getLogger(FirebaseAdminTokenVerifier.class);

    private final FirebaseApp firebaseApp;

    public FirebaseAdminTokenVerifier(FirebaseApp firebaseApp) {
        this.firebaseApp = firebaseApp;
    }

    @Override
    public Optional<AuthenticatedUser> verify(String idToken) {
        try {
            FirebaseToken decoded = FirebaseAuth.getInstance(firebaseApp).verifyIdToken(idToken);
            String picture = decoded.getPicture() != null ? decoded.getPicture() : "";
            String name = decoded.getName() != null ? decoded.getName() : "";
            String email = decoded.getEmail() != null ? decoded.getEmail() : "";
            return Optional.of(new AuthenticatedUser(decoded.getUid(), email, name, picture));
        } catch (FirebaseAuthException | IllegalArgumentException ex) {
            log.debug("Rejected invalid Firebase ID token: {}", ex.getMessage());
            return Optional.empty();
        }
    }
}
