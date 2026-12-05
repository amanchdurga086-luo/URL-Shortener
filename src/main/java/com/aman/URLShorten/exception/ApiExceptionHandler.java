package com.aman.URLShorten.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;

import com.aman.URLShorten.dto.ApiErrorResponse;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiErrorResponse> handleInvalidRequest(MethodArgumentNotValidException exception) {
		return errorResponse(
				HttpStatus.BAD_REQUEST,
				"Invalid URL provided. Please enter a valid HTTP or HTTPS URL."
		);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiErrorResponse> handleMalformedRequest(HttpMessageNotReadableException exception) {
		return errorResponse(
				HttpStatus.BAD_REQUEST,
				"Invalid URL provided. Please enter a valid HTTP or HTTPS URL."
		);
	}

	@ExceptionHandler(ShortUrlNotFoundException.class)
	public ResponseEntity<ApiErrorResponse> handleShortUrlNotFound(ShortUrlNotFoundException exception) {
		return errorResponse(HttpStatus.NOT_FOUND, exception.getMessage());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiErrorResponse> handleUnexpectedError(Exception exception) {
		return errorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred.");
	}

	private ResponseEntity<ApiErrorResponse> errorResponse(HttpStatus status, String message) {
		ApiErrorResponse response = new ApiErrorResponse(status.value(), status.getReasonPhrase(), message);
		return ResponseEntity.status(status).body(response);
	}
}
