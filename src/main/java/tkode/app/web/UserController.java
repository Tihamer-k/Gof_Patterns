package tkode.app.web;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tkode.app.config.AppProperties;
import tkode.app.domain.AuthenticatedUser;
import tkode.app.service.PatternCatalogService;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class UserController {

    private final AppProperties properties;
    private final PatternCatalogService catalogService;

    public UserController(AppProperties properties, PatternCatalogService catalogService) {
        this.properties = properties;
        this.catalogService = catalogService;
    }

    @GetMapping("/me")
    public AuthenticatedUser currentUser(@AuthenticationPrincipal AuthenticatedUser user) {
        return user;
    }

    @GetMapping("/meta")
    public Map<String, Object> metadata() {
        return Map.of(
                "name", "GoF Patterns Lab",
                "version", properties.version(),
                "gitSha", properties.gitSha(),
                "javaVersion", System.getProperty("java.version"),
                "patternCount", catalogService.count()
        );
    }
}
