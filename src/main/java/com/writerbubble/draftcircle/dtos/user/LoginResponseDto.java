package com.writerbubble.draftcircle.dtos.user;

public class LoginResponseDto {
    private String token;
    private String bearer;
    private Long id;
    private String username;
    private String email;
    private String name;

    public LoginResponseDto(String token, String bearer, Long id, String username, String email, String name) {
        this.token = token;
        this.bearer = bearer;
        this.id = id;
        this.username = username;
        this.email = email;
        this.name = name;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getBearer() {
        return bearer;
    }

    public void setBearer(String bearer) {
        this.bearer = bearer;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
