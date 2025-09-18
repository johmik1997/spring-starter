package com.edis.edis.exception;

public class UserNameNotFoundException extends RuntimeException{
    public UserNameNotFoundException(String msg) {
        super(msg);
    }
}
