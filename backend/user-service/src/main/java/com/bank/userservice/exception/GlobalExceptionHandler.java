package com.bank.userservice.exception;

import com.bank.userservice.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = Logger.getLogger(GlobalExceptionHandler.class.getName());

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        
        String traceId = request.getHeader("X-Trace-ID");
        
        logger.warning("Validation error [TraceID: " + traceId + "] " + ex.getMessage());
        
        ErrorResponse errorResponse = new ErrorResponse(
            "VALIDATION_001",
            "Validation failed",
            "Request validation failed",
            HttpStatus.BAD_REQUEST.value(),
            request.getRequestURI(),
            "user-service"
        );
        errorResponse.setTraceId(traceId);
        
        List<ErrorResponse.ValidationError> validationErrors = new ArrayList<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            String rejectedValue = String.valueOf(((FieldError) error).getRejectedValue());
            validationErrors.add(new ErrorResponse.ValidationError(fieldName, rejectedValue, errorMessage));
        });
        
        errorResponse.setValidationErrors(validationErrors);
        
        return ResponseEntity.badRequest().body(errorResponse);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolationException(
            ConstraintViolationException ex, HttpServletRequest request) {
        
        String traceId = request.getHeader("X-Trace-ID");
        
        logger.warning("Constraint violation [TraceID: " + traceId + "] " + ex.getMessage());
        
        ErrorResponse errorResponse = new ErrorResponse(
            "VALIDATION_002",
            "Constraint violation",
            ex.getMessage(),
            HttpStatus.BAD_REQUEST.value(),
            request.getRequestURI(),
            "user-service"
        );
        errorResponse.setTraceId(traceId);
        
        return ResponseEntity.badRequest().body(errorResponse);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentialsException(
            BadCredentialsException ex, HttpServletRequest request) {
        
        String traceId = request.getHeader("X-Trace-ID");
        
        logger.warning("Bad credentials [TraceID: " + traceId + "] " + ex.getMessage());
        
        ErrorResponse errorResponse = new ErrorResponse(
            "AUTH_001",
            "Invalid credentials",
            "The provided credentials are invalid",
            HttpStatus.UNAUTHORIZED.value(),
            request.getRequestURI(),
            "user-service"
        );
        errorResponse.setTraceId(traceId);
        
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(
            AccessDeniedException ex, HttpServletRequest request) {
        
        String traceId = request.getHeader("X-Trace-ID");
        
        logger.warning("Access denied [TraceID: " + traceId + "] " + ex.getMessage());
        
        ErrorResponse errorResponse = new ErrorResponse(
            "AUTH_002",
            "Access denied",
            "You don't have permission to access this resource",
            HttpStatus.FORBIDDEN.value(),
            request.getRequestURI(),
            "user-service"
        );
        errorResponse.setTraceId(traceId);
        
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
            IllegalArgumentException ex, HttpServletRequest request) {
        
        String traceId = request.getHeader("X-Trace-ID");
        
        logger.warning("Illegal argument [TraceID: " + traceId + "] " + ex.getMessage());
        
        ErrorResponse errorResponse = new ErrorResponse(
            "BUSINESS_001",
            "Invalid argument",
            ex.getMessage(),
            HttpStatus.BAD_REQUEST.value(),
            request.getRequestURI(),
            "user-service"
        );
        errorResponse.setTraceId(traceId);
        
        return ResponseEntity.badRequest().body(errorResponse);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(
            RuntimeException ex, HttpServletRequest request) {
        
        String traceId = request.getHeader("X-Trace-ID");
        
        logger.severe("Runtime exception [TraceID: " + traceId + "] " + ex.getMessage());
        
        ErrorResponse errorResponse = new ErrorResponse(
            "RUNTIME_001",
            "Runtime error",
            "An unexpected runtime error occurred",
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            request.getRequestURI(),
            "user-service"
        );
        errorResponse.setTraceId(traceId);
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest request) {
        
        String traceId = request.getHeader("X-Trace-ID");
        
        logger.severe("Unhandled exception [TraceID: " + traceId + "] " + ex.getMessage());
        ex.printStackTrace();
        
        ErrorResponse errorResponse = new ErrorResponse(
            "SYSTEM_001",
            "Internal server error",
            "An unexpected error occurred. Please try again later.",
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            request.getRequestURI(),
            "user-service"
        );
        errorResponse.setTraceId(traceId);
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
} 