package com.pethome.controller;

import com.pethome.common.ApiResponse;
import com.pethome.service.PetHomeService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final PetHomeService service;
    public AuthController(PetHomeService service) { this.service = service; }
    @PostMapping("/login") public ApiResponse<Map<String,Object>> login(@RequestBody Map<String,Object> body) {
        return ApiResponse.ok(service.login(str(body.get("username")), str(body.get("password")), str(body.get("role"))));
    }
    @PostMapping("/register") public ApiResponse<Map<String,Object>> register(@RequestBody Map<String,Object> body) { return ApiResponse.ok("注册成功", service.register(body)); }
    @GetMapping("/profile") public ApiResponse<Map<String,Object>> profile(HttpServletRequest req) {
        return ApiResponse.ok(service.profile(Long.valueOf(String.valueOf(req.getAttribute("uid"))), String.valueOf(req.getAttribute("role"))));
    }
    @PutMapping("/password") public ApiResponse<Void> password(@RequestBody Map<String,Object> body, HttpServletRequest req) {
        service.changePassword(Long.valueOf(String.valueOf(req.getAttribute("uid"))), String.valueOf(req.getAttribute("role")), str(body.get("oldPassword")), str(body.get("newPassword")));
        return ApiResponse.ok("密码已修改", null);
    }
    private String str(Object v) { return v == null ? "" : String.valueOf(v); }
}
