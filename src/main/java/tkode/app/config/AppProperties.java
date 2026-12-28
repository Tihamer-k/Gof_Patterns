package tkode.app.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        String version,
        String gitSha,
        String firebaseProjectId,
        String firestoreDatabaseId,
        boolean firebaseEnabled
) {
}
