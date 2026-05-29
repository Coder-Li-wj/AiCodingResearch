package com.demo.dto;

public class LoginResponse {
    private String token;
    private String userName;
    private String storeName;

    public LoginResponse() {}

    public LoginResponse(String token, String userName, String storeName) {
        this.token = token;
        this.userName = userName;
        this.storeName = storeName;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }
}
