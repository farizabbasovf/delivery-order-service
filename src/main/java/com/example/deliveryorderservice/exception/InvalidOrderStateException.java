package com.example.deliveryorderservice.exception;

import jakarta.persistence.criteria.CriteriaBuilder;

public class InvalidOrderStateException extends RuntimeException{
    public InvalidOrderStateException(String message){
        super(message);
    }
}
