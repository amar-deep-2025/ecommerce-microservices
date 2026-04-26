package com.ecom.product_service.exception;

import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(org.springframework.http.HttpStatus.CONFLICT)
public class ProductAlReadyExistFoundException extends RuntimeException{

    public ProductAlReadyExistFoundException(String message) {
        super(message);
    }
}
