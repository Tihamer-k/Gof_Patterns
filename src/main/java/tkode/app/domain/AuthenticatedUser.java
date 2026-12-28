package tkode.app.domain;

public record AuthenticatedUser(
        String uid,
        String email,
        String name,
        String picture
) {
}
