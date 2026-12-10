package com.phoneshop.backend.exception;

import com.phoneshop.backend.dto.ErrorResponseDto;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Turns every exception into the project's {@link ErrorResponseDto} body.
 * <p>
 * Extends {@link ResponseEntityExceptionHandler} so all standard Spring MVC exceptions
 * (404 no route, 405 wrong method, 400 unreadable body / missing param, ...) keep their
 * correct status and only the body format is replaced.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI(), null);
    }

    /** e.g. {@code GET /api/v1/products/abc} where an id is a Long. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDto> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                                               HttpServletRequest request) {
        String message = "Invalid value '" + ex.getValue() + "' for parameter '" + ex.getName() + "'";
        return build(HttpStatus.BAD_REQUEST, message, request.getRequestURI(), null);
    }

    /** Fallback: never leak exception details or stack traces to the client. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error on {} {}", request.getMethod(), request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred",
                request.getRequestURI(), null);
    }

    /** {@code @Valid} request body failed: 400 with one message per field. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(fe.getField(), fe.getDefaultMessage());
        }
        return new ResponseEntity<>(
                body(status, "Validation failed", pathOf(request), fieldErrors), headers, status);
    }

    /** Unreadable / malformed JSON: fixed message so parser internals are not exposed. */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        return new ResponseEntity<>(
                body(status, "Malformed request body", pathOf(request), null), headers, status);
    }

    /** Every other Spring MVC exception: keep Spring's status and message, use our body. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
                                                             HttpHeaders headers,
                                                             HttpStatusCode status,
                                                             WebRequest request) {
        String message;
        if (body instanceof ProblemDetail pd && pd.getDetail() != null) {
            message = pd.getDetail();
        } else if (status.is4xxClientError() && ex.getMessage() != null) {
            message = ex.getMessage();
        } else {
            message = reasonOf(status);
        }
        if (status.is5xxServerError()) {
            log.error("Server error on {}", pathOf(request), ex);
        }
        return new ResponseEntity<>(body(status, message, pathOf(request), null), headers, status);
    }

    private static ResponseEntity<ErrorResponseDto> build(HttpStatus status, String message,
                                                          String path, Map<String, String> fieldErrors) {
        return ResponseEntity.status(status).body(body(status, message, path, fieldErrors));
    }

    private static ErrorResponseDto body(HttpStatusCode status, String message,
                                         String path, Map<String, String> fieldErrors) {
        return new ErrorResponseDto(Instant.now(), status.value(), reasonOf(status),
                message, path, fieldErrors);
    }

    private static String reasonOf(HttpStatusCode status) {
        HttpStatus resolved = HttpStatus.resolve(status.value());
        return resolved != null ? resolved.getReasonPhrase() : String.valueOf(status.value());
    }

    private static String pathOf(WebRequest request) {
        return request instanceof ServletWebRequest swr ? swr.getRequest().getRequestURI() : null;
    }
}
