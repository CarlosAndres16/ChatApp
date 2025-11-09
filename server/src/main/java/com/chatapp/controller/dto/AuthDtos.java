package com.chatapp.controller.dto;

public class AuthDtos {
    public static class RegisterReq { public String username; public String password;/* public String ipv4;*/ }
    public static class LoginReq { public String username; public String password; /*public String ipv4; */}
    public static class LoginRes { public String token; public Long userId; public String username; public long pending; }
}
