package com.nudge.backend.module.auth.controller;

import com.nudge.backend.common.result.R;
import com.nudge.backend.module.auth.dto.*;
import com.nudge.backend.module.auth.service.UserAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class UserAuthController {

    private final UserAuthService userAuthService;

    @PostMapping("/register")
    public R<TokenResponse> register(@Valid @RequestBody UserRegisterRequest request) {
        TokenResponse response = userAuthService.register(request.getUsername(), request.getPassword());
        return R.ok(response);
    }

    @PostMapping("/login")
    public R<TokenResponse> login(@Valid @RequestBody UserLoginRequest request) {
        TokenResponse response = userAuthService.login(request.getUsername(), request.getPassword());
        return R.ok(response);
    }

    @PostMapping("/token/refresh")
    public R<TokenResponse> refreshToken(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        TokenResponse response = userAuthService.refreshToken(refreshToken);
        return R.ok(response);
    }
}
