package com.ecommerce.project.exception;

import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ecommerce.project.payload.ApiResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> methodArgumentNotValidException(MethodArgumentNotValidException ex) {
		HashMap<String, String> response = new HashMap<>();
		ex.getBindingResult().getAllErrors().forEach(err -> {
			String feildName = ((FieldError) err).getField();
			String message = err.getDefaultMessage();
			response.put(feildName, message);
		});

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	}

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiResponse> resourceNotFoundException(ResourceNotFoundException ex) {

		String message = ex.getMessage();
		ApiResponse apiResponse = new ApiResponse(message, false);
		
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiResponse);

	}

	@ExceptionHandler(ApiException.class)
	public ResponseEntity<ApiResponse> apiException(ApiException ex) {
		
		String message = ex.getMessage();
		ApiResponse response =  new ApiResponse(message,false);
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);

	}

}
