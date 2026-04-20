package com.iufallstudie.pm.auth.service;

import com.iufallstudie.pm.auth.api.dto.LoginRequest;
import com.iufallstudie.pm.auth.api.dto.LoginResponse;
import com.iufallstudie.pm.common.security.JwtService;
import com.iufallstudie.pm.common.security.PmUserDetails;
import com.iufallstudie.pm.user.api.dto.UserResponse;
import com.iufallstudie.pm.user.service.UserMapper;
import com.iufallstudie.pm.user.service.UserService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;
    private final UserMapper userMapper;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       UserService userService,
                       UserMapper userMapper) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userService = userService;
        this.userMapper = userMapper;
    }

    public LoginResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password()));
            PmUserDetails principal = (PmUserDetails) authentication.getPrincipal();

            JwtService.TokenPayload payload = jwtService.generate(principal);
            UserResponse user = userMapper.toResponse(userService.loadUser(principal.getId()));

            return new LoginResponse(payload.token(), "Bearer", payload.expiresAt(), user);
        } catch (DisabledException ex) {
            throw new InvalidCredentialsException("Nutzerkonto ist deaktiviert");
        } catch (AuthenticationException ex) {
            throw new InvalidCredentialsException("Ungültige Anmeldedaten");
        }
    }
}
