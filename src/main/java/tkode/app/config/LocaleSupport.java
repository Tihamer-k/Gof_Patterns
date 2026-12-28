package tkode.app.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;

import java.util.List;
import java.util.Locale;

public final class LocaleSupport {

    public static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("es");
    public static final Locale ENGLISH_LOCALE = Locale.ENGLISH;
    public static final List<Locale> SUPPORTED_LOCALES = List.of(DEFAULT_LOCALE, ENGLISH_LOCALE);

    private LocaleSupport() {}

    public static boolean isEnglish(Locale locale) {
        return locale != null && "en".equalsIgnoreCase(locale.getLanguage());
    }

    public static Locale resolve(HttpServletRequest request, String langParam) {
        if (langParam != null && !langParam.isBlank()) {
            String normalized = langParam.trim().toLowerCase(Locale.ROOT);
            return normalized.startsWith("en") ? ENGLISH_LOCALE : DEFAULT_LOCALE;
        }
        if (request == null) {
            return DEFAULT_LOCALE;
        }
        String acceptLanguage = request.getHeader(HttpHeaders.ACCEPT_LANGUAGE);
        if (acceptLanguage == null || acceptLanguage.isBlank()) {
            return DEFAULT_LOCALE;
        }
        try {
            List<Locale.LanguageRange> ranges = Locale.LanguageRange.parse(acceptLanguage);
            Locale matched = Locale.lookup(ranges, SUPPORTED_LOCALES);
            if (matched != null && "en".equalsIgnoreCase(matched.getLanguage())) {
                return ENGLISH_LOCALE;
            }
            return DEFAULT_LOCALE;
        } catch (IllegalArgumentException ex) {
            return DEFAULT_LOCALE;
        }
    }

    public static String tr(Locale locale, String es, String en) {
        return isEnglish(locale) ? en : es;
    }

    public static String tr(boolean english, String es, String en) {
        return english ? en : es;
    }
}
