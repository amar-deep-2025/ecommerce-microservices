package com.ecom.product_service.exception;

import com.ecom.product_service.dto.ApiResponseDto;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.Date;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CategoryNotFoundException.class)
    public String handleCategoryNotFoundException(CategoryNotFoundException ex) {
        return ex.getMessage();
    }
    @ExceptionHandler(CategoryAlreadyExistException.class)
    public String handleCategoryAlreadyExistException(CategoryAlreadyExistException ex) {
        return ex.getMessage();
    }
    @ExceptionHandler(ProductNotFoundException.class)
    public String handleProductNotFoundException(ProductNotFoundException ex) {
        return ex.getMessage();
    }
    @ExceptionHandler(ProductAlReadyExistFoundException.class)
    public String handleProductAlReadyExistFoundException(ProductAlReadyExistFoundException ex) {
        return ex.getMessage();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseDto> handleGenericException(Exception ex, WebRequest webRequest,
                                                                 HttpServletRequest request){
        ApiResponseDto response=new ApiResponseDto(
                request.getRequestURI(),
                ex.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                LocalDateTime.now()


        );
        return new ResponseEntity<>(response,HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
