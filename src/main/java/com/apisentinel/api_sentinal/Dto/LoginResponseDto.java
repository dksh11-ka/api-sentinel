package com.apisentinel.api_sentinal.Dto;

public class LoginResponseDto {

    private String token;
    private String message;

    public LoginResponseDto() {
    }

    public LoginResponseDto(String message, String token) {
        this.message = message;
        this.token = token;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
