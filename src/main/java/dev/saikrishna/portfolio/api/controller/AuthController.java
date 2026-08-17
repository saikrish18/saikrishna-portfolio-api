package dev.saikrishna.portfolio.api.controller;

import dev.saikrishna.portfolio.api.dto.auth.LoginRequest;
import dev.saikrishna.portfolio.api.dto.auth.LoginResponse;
import dev.saikrishna.portfolio.api.exception.TooManyRequestsException;
import dev.saikrishna.portfolio.api.repository.UserRepository;
import dev.saikrishna.portfolio.api.security.JwtService;
import dev.saikrishna.portfolio.api.security.LoginRateLimiter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final LoginRateLimiter rateLimiter;

    public AuthController(
        AuthenticationManager authenticationManager,
        UserRepository userRepository,
        JwtService jwtService,
        LoginRateLimiter rateLimiter
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        String ip = httpRequest.getRemoteAddr();

        if (rateLimiter.isBlocked(ip)) {
            throw new TooManyRequestsException("Too many failed login attempts. Try again later.");
        }

        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        } catch (BadCredentialsException e) {
            rateLimiter.recordFailure(ip);
            throw e;
        }

        rateLimiter.recordSuccess(ip);

        var user = userRepository.findByEmail(request.email()).orElseThrow();
        String token = jwtService.issueToken(user.getId().toString(), user.getRole().name());
        return new LoginResponse(token, jwtService.expirationOf(token));
    }
}
