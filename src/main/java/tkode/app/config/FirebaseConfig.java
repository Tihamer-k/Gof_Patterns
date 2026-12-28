package tkode.app.config;

import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.time.Instant;
import java.util.Date;

@Configuration
@ConditionalOnProperty(prefix = "app", name = "firebase-enabled", havingValue = "true", matchIfMissing = true)
public class FirebaseConfig {

    private static final Logger log = LoggerFactory.getLogger(FirebaseConfig.class);

    @Bean
    public FirebaseApp firebaseApp(AppProperties properties) {
        if (!FirebaseApp.getApps().isEmpty()) {
            return FirebaseApp.getInstance();
        }
        GoogleCredentials credentials = resolveCredentials();
        FirebaseOptions options = FirebaseOptions.builder()
                .setCredentials(credentials)
                .setProjectId(properties.firebaseProjectId())
                .build();
        log.info("Initializing FirebaseApp for project {}", properties.firebaseProjectId());
        return FirebaseApp.initializeApp(options);
    }

    @Bean
    public FirebaseTokenVerifier firebaseTokenVerifier(FirebaseApp firebaseApp) {
        return new FirebaseAdminTokenVerifier(firebaseApp);
    }

    private GoogleCredentials resolveCredentials() {
        try {
            return GoogleCredentials.getApplicationDefault();
        } catch (IOException ex) {
            log.warn("Application Default Credentials not available locally; initializing FirebaseAuth with public-key verification only.");
            return GoogleCredentials.create(new AccessToken("public-key-only", Date.from(Instant.now().plusSeconds(3600))));
        }
    }
}
