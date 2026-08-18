package com.example.Start_up_crm_client_service.config;

import feign.Retryer;
import feign.RetryableException;
import feign.Response;
import feign.codec.ErrorDecoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Date;

/**
 * Retry configuration applied to Feign clients (e.g. AuthServiceClient) that call
 * other microservices such as startup-authentication-service.
 *
 * Retries transient failures (connection refused, timeouts, 5xx responses) so a
 * momentary blip in a downstream service doesn't fail the request immediately.
 * 4xx errors (bad request, unauthorized, not found, validation errors, etc.) are
 * NOT retried since retrying them would just fail the same way again.
 */
@Configuration
public class FeignRetryConfig {

    private static final Logger log = LoggerFactory.getLogger(FeignRetryConfig.class);

    /**
     * period        = initial delay before first retry (ms)
     * maxPeriod     = cap on delay between retries (ms), backs off up to this
     * maxAttempts   = total attempts including the first call (so 4 = 1 try + 3 retries)
     */
    @Bean
    public Retryer feignRetryer() {
        return new Retryer.Default(500, 3000, 4);
    }

    /**
     * Converts 5xx / connectivity-style errors into feign.RetryableException so the
     * Retryer above actually kicks in for them (Feign only auto-retries raw IOExceptions
     * by default; 5xx HTTP responses need to be explicitly marked retryable).
     */
    @Bean
    public ErrorDecoder feignErrorDecoder() {
        return new RetryOn5xxErrorDecoder();
    }

    static class RetryOn5xxErrorDecoder implements ErrorDecoder {
        private final ErrorDecoder defaultDecoder = new Default();

        @Override
        public Exception decode(String methodKey, Response response) {
            if (response.status() >= 500 && response.status() <= 599) {
                log.warn("Retryable error from {} - status {}. Will retry.", methodKey, response.status());
                return new RetryableException(
                        response.status(),
                        "Server error on " + methodKey + ", retrying",
                        response.request().httpMethod(),
                        (Long) null,
                        response.request()
                );
            }
            // 4xx and everything else: fail fast, don't retry
            return defaultDecoder.decode(methodKey, response);
        }
    }
}