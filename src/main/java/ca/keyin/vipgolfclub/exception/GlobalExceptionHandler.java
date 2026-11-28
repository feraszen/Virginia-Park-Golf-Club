package ca.keyin.vipgolfclub.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ValidationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.*;
import org.springframework.web.bind.MissingServletRequestParameterException;
import java.time.Instant;
import java.util.*;

@RestControllerAdvice(basePackages = "ca.keyin.vipgolfclub.controller")
public class GlobalExceptionHandler {

	public record ApiError(Instant timestamp, int status, String message, String path, Map<String, String> errors) {
	}

	private ResponseEntity<ApiError> error(HttpStatus status, String message, HttpServletRequest request,
			Map<String, String> errors) {
		return ResponseEntity.status(status)
			.body(new ApiError(Instant.now(), status.value(), message, request.getRequestURI(), errors));
	}

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiError> missing(ResourceNotFoundException ex, HttpServletRequest request) {
		return error(HttpStatus.NOT_FOUND, ex.getMessage(), request, Map.of());
	}

	@ExceptionHandler({ ConflictException.class, DataIntegrityViolationException.class })
	public ResponseEntity<ApiError> conflict(Exception ex, HttpServletRequest request) {
		return error(HttpStatus.CONFLICT,
				ex instanceof ConflictException ? ex.getMessage() : "Data conflicts with an existing record", request,
				Map.of());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiError> invalid(MethodArgumentNotValidException ex, HttpServletRequest request) {
		Map<String, String> errors = new TreeMap<>();
		ex.getBindingResult().getFieldErrors().forEach(e -> errors.putIfAbsent(e.getField(), e.getDefaultMessage()));
		return error(HttpStatus.BAD_REQUEST, "Validation failed", request, errors);
	}

	@ExceptionHandler({ IllegalArgumentException.class, ValidationException.class,
			MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class,
			HttpMessageNotReadableException.class, HandlerMethodValidationException.class })
	public ResponseEntity<ApiError> badRequest(Exception ex, HttpServletRequest request) {
		return error(HttpStatus.BAD_REQUEST,
				"Invalid request parameters or body. Check required fields, dates and enum values.", request, Map.of());
	}

}
