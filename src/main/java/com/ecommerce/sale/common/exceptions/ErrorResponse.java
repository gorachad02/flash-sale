package com.ecommerce.sale.common.exceptions;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import org.springframework.http.HttpStatus;

@JsonInclude(Include.NON_EMPTY)
public record ErrorResponse(Instant timestamp,
                            int status,
                            String error,
                            String message,
                            String path,
                            Map<String, String> problemDetails) {

    public static ErrorResponse of(HttpStatus status, String error, String message, String path) {
        return new ErrorResponse.Builder()
                .setTimestamp(Instant.now())
                .setStatus(status.value())
                .setError(error)
                .setMessage(message)
                .setPath(path)
                .build();
    }

    public static ErrorResponse validationProblem(HttpStatus status, String error, String message, String path, Map<String, String> problemDetails) {
        return new ErrorResponse.Builder()
                .setTimestamp(Instant.now())
                .setStatus(status.value())
                .setError(error)
                .setMessage(message)
                .setPath(path)
                .setProblemDetails(problemDetails)
                .build();
    }

    private static class Builder {

        private Instant timestamp;
        private int status;
        private String error;
        private String message;
        private String path;
        private Map<String, String> problemDetails;

        public Builder setTimestamp(Instant timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Builder setStatus(int status) {
            this.status = status;
            return this;
        }

        public Builder setError(String error) {
            this.error = error;
            return this;
        }

        public Builder setMessage(String message) {
            this.message = message;
            return this;
        }

        public Builder setPath(String path) {
            this.path = path;
            return this;
        }

        public Builder setProblemDetails(Map<String, String> problemDetails) {
            this.problemDetails = Collections.unmodifiableMap(problemDetails);
            return this;
        }

        public ErrorResponse build() {
            return new ErrorResponse(timestamp, status, error, message, path, problemDetails);
        }
    }
}
