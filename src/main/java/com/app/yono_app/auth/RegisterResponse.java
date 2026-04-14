package com.app.yono_app.auth;

public class RegisterResponse {
    private String message;
    private String accountNumber;

    public RegisterResponse(String message, String accountNumber) {
        this.message = message;
        this.accountNumber = accountNumber;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
}

