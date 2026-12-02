package com.example.nekoqr.exception;

public class AliasAlreadyTakenException extends RuntimeException{

    public AliasAlreadyTakenException(String alias) {
        super("This alias is already taken : " + alias);
    }

}
