package com.fulfillment.inventory_service.exception;

public class InvalidReservationException extends RuntimeException{
    public InvalidReservationException(String message){
        super(message);
    }
}
