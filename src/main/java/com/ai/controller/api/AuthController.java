package com.ai.controller.api;

import com.ai.dto.ApiResponse;
import com.ai.dto.AuthRequestDTO;
import com.ai.dto.AuthResponseDTO;
import com.ai.dto.RefreshTokenRequest;
import com.ai.entity.User;
import com.ai.security.JwtService;
import com.ai.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponseDTO>> register(@Valid @RequestBody AuthRequestDTO request) {
        User user = authService.register(request);

        // Load UserDetails for token generation
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        String token = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        AuthResponseDTO response = AuthResponseDTO.builder()
                .token(token)
                .refreshToken(refreshToken)
                .username(user.getUsername())
                .email(user.getEmail())
                .role(User.Role.valueOf(user.getRole().name()))
                .build();

        return ResponseEntity.ok(ApiResponse.success("Đăng ký thành công", response));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponseDTO>> login(@Valid @RequestBody AuthRequestDTO request) {
        User user = authService.authenticate(request);

        // Load UserDetails for token generation
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        String token = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        AuthResponseDTO response = AuthResponseDTO.builder()
                .token(token)
                .refreshToken(refreshToken)
                .username(user.getUsername())
                .email(user.getEmail())
                .role(User.Role.valueOf(user.getRole().name()))
                .build();

        return ResponseEntity.ok(ApiResponse.success("Đăng nhập thành công", response));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponseDTO>> refresh(@RequestBody RefreshTokenRequest request) {
        // Validate refresh token and generate new access token
        String username = jwtService.extractUsername(request.getRefreshToken());
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

        if (jwtService.isTokenValid(request.getRefreshToken(), userDetails)) {
            String newToken = jwtService.generateToken(userDetails);

            AuthResponseDTO response = AuthResponseDTO.builder()
                    .token(newToken)
                    .refreshToken(request.getRefreshToken())
                    .username(username)
                    .build();

            return ResponseEntity.ok(ApiResponse.success("Token refreshed", response));
        }

        return ResponseEntity.badRequest().body(ApiResponse.error("Invalid refresh token"));
    }
}