package lk.acpt.akalanka_hotel_pos_backend.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private final Jwt jwt = new Jwt();
    private final Cors cors = new Cors();
    private String timeZone = "Asia/Colombo";

    @Getter
    @Setter
    public static class Jwt {
        /** Base64-encoded HMAC secret, at least 32 bytes once decoded. */
        private String secret;
        private long expirationMs = 43_200_000L;
    }

    @Getter
    @Setter
    public static class Cors {
        private List<String> allowedOrigins = new ArrayList<>(List.of("http://localhost:5173"));
    }
}
