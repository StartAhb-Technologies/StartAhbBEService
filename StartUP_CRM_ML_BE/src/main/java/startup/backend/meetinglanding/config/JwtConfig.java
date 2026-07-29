package startup.backend.meetinglanding.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Configuration
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {

    /**
     * The secret key used for signing and verifying JWTs.
     * It is critical that this key is kept secure and not exposed.
     */
    private String secretKey="yNgtid3K/XZoquaZ7UWVVk7z524Zyr92dR5D8Fd4BK8=";

    /**
     * The expiration time for JWT access tokens, in milliseconds.
     * Defines the duration for which an access token remains valid.
     */
    private long expirationMs;

    /**
     * The expiration time for JWT refresh tokens, in milliseconds.
     * Specifies how long refresh tokens remain valid for obtaining new access tokens.
     */
    private long refreshExpirationMs;


}