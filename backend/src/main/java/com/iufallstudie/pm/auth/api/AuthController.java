package com.iufallstudie.pm.auth.api;

import com.iufallstudie.pm.auth.api.dto.LoginRequest;
import com.iufallstudie.pm.auth.api.dto.LoginResponse;
import com.iufallstudie.pm.auth.service.AuthService;
import com.iufallstudie.pm.common.security.CurrentUser;
import com.iufallstudie.pm.user.api.dto.UserResponse;
import com.iufallstudie.pm.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout() {
        // Stateless JWT: Client verwirft das Token; Server-seitig ist nichts zu tun.
    }

    @GetMapping("/me")
    public UserResponse me() {
        return userService.getUser(CurrentUser.id());
    }
}
