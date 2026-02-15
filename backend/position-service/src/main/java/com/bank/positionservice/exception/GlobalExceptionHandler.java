package com.bank.positionservice.exception;

import com.bank.positionservice.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.logging.Logger;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = Logger.getLogger(GlobalExceptionHandler.class.getName());

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex, HttpServletRequest request) {
        log.warning("Bad request mapping: " + ex.getMessage());
        return buildErrorResponse("ERR_400", ex.getMessage(), "Invalid argument provided", HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex, HttpServletRequest request) {
        return buildErrorResponse("ERR_400", "Validation failed", ex.getBindingResult().getAllErrors().get(0).getDefaultMessage(), HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException ex, HttpServletRequest request) {
        log.severe("Runtime Exception: " + ex.getMessage());
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        if (ex.getMessage() != null && (ex.getMessage().contains("not found") || ex.getMessage().contains("Not found"))) {
            status = HttpStatus.NOT_FOUND;
        } else if (ex.getMessage() != null && ex.getMessage().contains("already exists")) {
            status = HttpStatus.CONFLICT;
        }
        return buildErrorResponse(
                status == HttpStatus.NOT_FOUND ? "ERR_404" : (status == HttpStatus.CONFLICT ? "ERR_409" : "ERR_500"),
                ex.getMessage(),
                ex.toString(),
                status,
                request
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAllUncaughtException(Exception ex, HttpServletRequest request) {
        log.severe("Uncaught Exception: " + ex.getMessage());
        return buildErrorResponse("ERR_500", "Internal Server Error", ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    private ResponseEntity<ErrorResponse> buildErrorResponse(String errorCode, String message, String details, HttpStatus status, HttpServletRequest request) {
        String traceId = request.getHeader("X-Trace-ID");
        ErrorResponse errorResponse = new ErrorResponse(errorCode, message, details, status.value(), request.getRequestURI(), "position-service");
        errorResponse.setTraceId(traceId);
        return new ResponseEntity<>(errorResponse, status);
    }
}
