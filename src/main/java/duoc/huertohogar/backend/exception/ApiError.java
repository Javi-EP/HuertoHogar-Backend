package duoc.huertohogar.backend.exception;

import lombok.Getter;

import java.time.Instant;
import java.util.Map;

@Getter
public class ApiError {

    private final Instant timestamp;
    private final int status;
    private final String error;
    private final String message;
    private final String path;
    private final Map<String, String> errores;

    public ApiError(int status, String error, String message, String path) {
        this(status, error, message, path, Map.of());
    }

    public ApiError(int status, String error, String message, String path, Map<String, String> errores) {
        this.timestamp = Instant.now();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
        this.errores = errores;
    }
}
