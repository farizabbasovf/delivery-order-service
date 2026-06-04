package com.example.deliveryorderservice.exception;

public class NoCourierAvailableException extends RuntimeException{
    public NoCourierAvailableException(){
        super("No corier is available at the moment. Order rejected.");
    }
}
