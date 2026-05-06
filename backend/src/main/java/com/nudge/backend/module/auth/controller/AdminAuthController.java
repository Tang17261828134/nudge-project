package com.nudge.backend.module.auth.controller;

import com.nudge.backend.common.result.R;
import com.nudge.backend.module.auth.dto.AdminLoginRequest;
import com.nudge.backend.module.auth.dto.TokenResponse;
import com.nudge.backend.module.auth.service.AdminAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    @PostMapping("/login")
    public R<TokenResponse> login(@Valid @RequestBody AdminLoginRequest request) {
        TokenResponse response = adminAuthService.login(request.getUsername(), request.getPassword());
        return R.ok(response);
    }

    @PostMapping("/token/refresh")
    public R<TokenResponse> refreshToken(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        TokenResponse response = adminAuthService.refreshToken(refreshToken);
        return R.ok(response);
    }
}
