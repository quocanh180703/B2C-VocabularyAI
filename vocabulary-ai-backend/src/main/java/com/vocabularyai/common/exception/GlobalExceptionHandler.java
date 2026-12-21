package com.vocabularyai.common.exception;

import com.vocabularyai.common.response.ApiResponse;
import com.vocabularyai.speaking.exception.AudioDurationException;
import com.vocabularyai.speaking.exception.FileSizeExceededException;
import com.vocabularyai.speaking.exception.InvalidAudioFormatException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.security.authentication.BadCredentialsException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Global Exception Handler for all REST endpoints
 * 
 * Xử lý các exception được throw từ toàn bộ application
 * và trả về response API thống nhất
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

        /**
         * Handle ResourceNotFoundException -> 404
         */
        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ApiResponse<?>> handleResourceNotFoundException(
                        ResourceNotFoundException ex, WebRequest request) {
                log.warn("Resource not found: {}", ex.getMessage());

                ApiResponse<?> response = ApiResponse.error(ex.getMessage());
                return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }

        /**
         * Handle BadRequestException -> 400
         */
        @ExceptionHandler(BadRequestException.class)
        public ResponseEntity<ApiResponse<?>> handleBadRequestException(
                        BadRequestException ex, WebRequest request) {
                log.warn("Bad request: {}", ex.getMessage());

                ApiResponse<?> response = ApiResponse.error(ex.getMessage());
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        /**
         * Handle UnauthorizedException -> 401
         */
        @ExceptionHandler(UnauthorizedException.class)
        public ResponseEntity<ApiResponse<?>> handleUnauthorizedException(
                        UnauthorizedException ex, WebRequest request) {
                log.warn("Unauthorized: {}", ex.getMessage());

                Map<String, Object> errorDetails = new HashMap<>();
                errorDetails.put("code", "UNAUTHORIZED");
                errorDetails.put("details", ex.getMessage());
                errorDetails.put("timestamp", LocalDateTime.now());

                ApiResponse<?> response = ApiResponse.error(ex.getMessage(), errorDetails);
                return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
        }

        /**
         * Handle BadCredentialsException (Spring Security) -> 401
         * Sai mật khẩu khi đăng nhập: AuthenticationManager.authenticate()
         * ném BadCredentialsException; không bắt ở đây thì Spring Boot trả 500.
         */
        @ExceptionHandler(BadCredentialsException.class)
        public ResponseEntity<ApiResponse<?>> handleBadCredentialsException(
                        BadCredentialsException ex, WebRequest request) {
                log.warn("Invalid credentials: {}", ex.getMessage());

                Map<String, Object> errorDetails = new HashMap<>();
                errorDetails.put("code", "UNAUTHORIZED");
                errorDetails.put("details", "Email hoặc username không hợp lệ");
                errorDetails.put("timestamp", LocalDateTime.now());

                ApiResponse<?> response = ApiResponse.error("Email hoặc username không hợp lệ", errorDetails);
                return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
        }

        /**
         * Handle ForbiddenException -> 403
         */
        @ExceptionHandler(ForbiddenException.class)
        public ResponseEntity<ApiResponse<?>> handleForbiddenException(
                        ForbiddenException ex, WebRequest request) {
                log.warn("Forbidden: {}", ex.getMessage());

                // TASK 6: Standardized error response
                Map<String, Object> errorDetails = new HashMap<>();
                errorDetails.put("code", "FORBIDDEN");
                errorDetails.put("details", ex.getMessage());
                errorDetails.put("timestamp", LocalDateTime.now());

                ApiResponse<?> response = ApiResponse.error(ex.getMessage(), errorDetails);
                return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
        }

        /**
         * Handle AccessDeniedException (Spring Security) -> 403
         * 
         * ✅ TASK 6: Standardized 403 Forbidden response
         */
        @ExceptionHandler(AccessDeniedException.class)
        public ResponseEntity<ApiResponse<?>> handleAccessDeniedException(
                        AccessDeniedException ex, WebRequest request) {
                log.warn("Access denied: {}", ex.getMessage());

                // TASK 6: Standardized error response
                Map<String, Object> errorDetails = new HashMap<>();
                errorDetails.put("code", "FORBIDDEN");
                errorDetails.put("details", "You don't have permission to access this resource");
                errorDetails.put("timestamp", LocalDateTime.now());

                ApiResponse<?> response = ApiResponse.error("Access denied", errorDetails);
                return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
        }

        /**
         * Handle ConflictException -> 409
         */
        @ExceptionHandler(ConflictException.class)
        public ResponseEntity<ApiResponse<?>> handleConflictException(
                        ConflictException ex, WebRequest request) {
                log.warn("Conflict: {}", ex.getMessage());
                ApiResponse<?> response = ApiResponse.error(ex.getMessage());
                return new ResponseEntity<>(response, HttpStatus.CONFLICT);
        }

        /**
         * Handle DuplicateResourceException -> 409
         */
        @ExceptionHandler(DuplicateResourceException.class)
        public ResponseEntity<ApiResponse<?>> handleDuplicateResourceException(
                        DuplicateResourceException ex, WebRequest request) {
                log.warn("Duplicate resource: {}", ex.getMessage());

                ApiResponse<?> response = ApiResponse.error(ex.getMessage());
                return new ResponseEntity<>(response, HttpStatus.CONFLICT);
        }

        /**
         * Handle ValidationException -> 400
         */
        @ExceptionHandler(ValidationException.class)
        public ResponseEntity<ApiResponse<?>> handleValidationException(
                        ValidationException ex, WebRequest request) {
                log.warn("Validation failed: {}", ex.getMessage());

                ApiResponse<?> response = ApiResponse.error(ex.getMessage(), ex.getErrors());
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        /**
         * Handle AIException -> 500
         */
        @ExceptionHandler(AIException.class)
        public ResponseEntity<ApiResponse<?>> handleAIException(
                        AIException ex, WebRequest request) {
                log.error("AI service error: {}", ex.getMessage(), ex);

                ApiResponse<?> response = ApiResponse.error("AI service error: " + ex.getMessage());
                return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        /**
         * Handle RateLimitExceededException -> 429
         */
        @ExceptionHandler(RateLimitExceededException.class)
        public ResponseEntity<ApiResponse<?>> handleRateLimitExceededException(
                        RateLimitExceededException ex, WebRequest request) {
                log.warn("Rate limit exceeded for user. Limit type: {}, Reset time: {}",
                                ex.getLimitType(), ex.getResetTimeUnix());

                Map<String, Object> errorData = new HashMap<>();
                errorData.put("resetTime", ex.getResetTimeUnix());
                errorData.put("limitType", ex.getLimitType());
                errorData.put("retryAfterSeconds", ex.getRetryAfterSeconds());

                ApiResponse<?> response = ApiResponse.error("Rate limit exceeded", errorData);

                return ResponseEntity
                                .status(HttpStatus.TOO_MANY_REQUESTS)
                                .header("Retry-After", String.valueOf(ex.getRetryAfterSeconds()))
                                .body(response);
        }

        /**
         * Handle QuotaExceededException -> 429
         */
        @ExceptionHandler(QuotaExceededException.class)
        public ResponseEntity<ApiResponse<?>> handleQuotaExceededException(
                        QuotaExceededException ex, WebRequest request) {
                log.warn("Daily feature quota exceeded: feature={}, used={}, limit={}",
                                ex.getFeature(), ex.getUsed(), ex.getLimit());

                ApiResponse<?> response = ApiResponse.errorWithCode(
                                "QUOTA_EXCEEDED",
                                ex.getMessage(),
                                ex.getData());

                return ResponseEntity
                                .status(HttpStatus.TOO_MANY_REQUESTS)
                                .body(response);
        }

        /**
         * Handle UpgradeRequiredException -> 429
         */
        @ExceptionHandler(UpgradeRequiredException.class)
        public ResponseEntity<ApiResponse<?>> handleUpgradeRequiredException(
                        UpgradeRequiredException ex, WebRequest request) {
                log.warn("Premium upgrade required for feature: {}", ex.getFeature());

                ApiResponse<?> response = ApiResponse.errorWithCode(
                                "UPGRADE_REQUIRED",
                                ex.getMessage(),
                                ex.getData());

                return ResponseEntity
                                .status(HttpStatus.TOO_MANY_REQUESTS)
                                .body(response);
        }

        /**
         * Handle ExternalServiceException -> 503
         */
        @ExceptionHandler(ExternalServiceException.class)
        public ResponseEntity<ApiResponse<?>> handleExternalServiceException(
                        ExternalServiceException ex, WebRequest request) {
                log.error("External service error: {}", ex.getMessage(), ex);

                ApiResponse<?> response = ApiResponse.error("External service unavailable");
                return new ResponseEntity<>(response, HttpStatus.SERVICE_UNAVAILABLE);
        }

        /**
         * Handle InvalidAudioFormatException -> 400
         */
        @ExceptionHandler(InvalidAudioFormatException.class)
        public ResponseEntity<ApiResponse<?>> handleInvalidAudioFormatException(
                        InvalidAudioFormatException ex, WebRequest request) {
                log.warn("Invalid audio format: {}", ex.getMessage());

                Map<String, Object> errorDetails = new HashMap<>();
                errorDetails.put("code", "INVALID_AUDIO_FORMAT");
                errorDetails.put("details", ex.getMessage());
                errorDetails.put("timestamp", LocalDateTime.now());

                ApiResponse<?> response = ApiResponse.error(ex.getMessage(), errorDetails);
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        /**
         * Handle FileSizeExceededException -> 413
         */
        @ExceptionHandler(FileSizeExceededException.class)
        public ResponseEntity<ApiResponse<?>> handleFileSizeExceededException(
                        FileSizeExceededException ex, WebRequest request) {
                log.warn("File size exceeded: {} bytes > {} bytes", ex.getActualSize(), ex.getMaxSize());

                Map<String, Object> errorDetails = new HashMap<>();
                errorDetails.put("code", "FILE_SIZE_EXCEEDED");
                errorDetails.put("maxSizeBytes", ex.getMaxSize());
                errorDetails.put("maxSizeMB", ex.getMaxSize() / (1024 * 1024));
                errorDetails.put("actualSizeBytes", ex.getActualSize());
                errorDetails.put("actualSizeMB", String.format("%.2f", ex.getActualSize() / (1024.0 * 1024.0)));
                errorDetails.put("message",
                                "Tập tin audio quá lớn. Vui lòng chọn tập tin nhỏ hơn "
                                                + (ex.getMaxSize() / (1024 * 1024)) + "MB");
                errorDetails.put("timestamp", LocalDateTime.now());

                ApiResponse<?> response = ApiResponse.error(ex.getMessage(), errorDetails);
                return new ResponseEntity<>(response, HttpStatus.PAYLOAD_TOO_LARGE);
        }

        /**
         * Handle AudioDurationException -> 400
         */
        @ExceptionHandler(AudioDurationException.class)
        public ResponseEntity<ApiResponse<?>> handleAudioDurationException(
                        AudioDurationException ex, WebRequest request) {
                log.warn("Invalid audio duration: {} seconds (min: {}, max: {})",
                                ex.getActualDurationSeconds(), ex.getMinDurationSeconds(), ex.getMaxDurationSeconds());

                Map<String, Object> errorDetails = new HashMap<>();
                errorDetails.put("code", "INVALID_AUDIO_DURATION");
                errorDetails.put("minDurationSeconds", ex.getMinDurationSeconds());
                errorDetails.put("maxDurationSeconds", ex.getMaxDurationSeconds());
                errorDetails.put("actualDurationSeconds", ex.getActualDurationSeconds());
                errorDetails.put("message", String.format("Độ dài âm thanh phải từ %d đến %d giây",
                                ex.getMinDurationSeconds(), ex.getMaxDurationSeconds()));
                errorDetails.put("timestamp", LocalDateTime.now());

                ApiResponse<?> response = ApiResponse.error(ex.getMessage(), errorDetails);
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        /**
         * Handle @Valid MethodArgumentNotValidException -> 400 with specific field message
         */
        @Override
        protected ResponseEntity<Object> handleMethodArgumentNotValid(
                        MethodArgumentNotValidException ex,
                        HttpHeaders headers,
                        HttpStatusCode status,
                        WebRequest request) {
                Map<String, String> fieldErrors = new HashMap<>();
                for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
                        fieldErrors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
                }
                String firstMessage = ex.getBindingResult().getFieldErrors().stream()
                                .map(FieldError::getDefaultMessage)
                                .filter(msg -> msg != null && !msg.isBlank())
                                .findFirst()
                                .orElse("Dữ liệu không hợp lệ");

                log.warn("Validation error: {} | fields={}", firstMessage, fieldErrors);
                ApiResponse<?> response = ApiResponse.error(firstMessage, fieldErrors);
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

}
