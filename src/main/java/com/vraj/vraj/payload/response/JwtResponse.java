package com.vraj.vraj.payload.response;

import java.util.List;

public class JwtResponse {
    
    private String token;
    private String type = "Bearer";
    private Long id;
    private String email;
    private List<String> permissions;
    
    public JwtResponse(String token, Long id, String email, List<String> permissions) {
        this.token = token;
        this.id = id;
        this.email = email;
        this.permissions = permissions;
    }
    
    public String getToken() { return token; }
    public String getType() { return type; }
    public Long getId() { return id; }
    public String getEmail() { return email; }
    public List<String> getPermissions() { return permissions; }
}