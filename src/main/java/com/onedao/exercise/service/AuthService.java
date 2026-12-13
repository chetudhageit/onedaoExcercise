package com.onedao.exercise.service;

import com.onedao.exercise.dto.*;
import com.onedao.exercise.exception.ApiException;
import com.onedao.exercise.model.User;
import com.onedao.exercise.repository.InMemoryUserRepository;
import com.onedao.exercise.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthService {
    private final InMemoryUserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final OtpService otp;
    private final GeoLocationService geo;
    private final boolean exposeOtp;

    public AuthService(InMemoryUserRepository users, PasswordEncoder encoder, JwtService jwt, OtpService otp,
                       GeoLocationService geo, @Value("${app.otp.expose-in-response:false}") boolean exposeOtp) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
        this.otp = otp;
        this.geo = geo;
        this.exposeOtp = exposeOtp;
    }

    public SignupResponse signup(SignupRequest r, HttpServletRequest http) {
        String country = geo.resolveCountry(http);
        if (geo.isBlocked(country))
            throw ApiException.forbidden("Sign-up is not available in your country (" + country + ")");

        String username = r.username().trim();
        String email = r.email().trim().toLowerCase(Locale.ROOT);
        if (r.password().toLowerCase(Locale.ROOT).contains(username.toLowerCase(Locale.ROOT)))
            throw ApiException.badRequest("Password must not contain the username");
        if (users.existsByUsername(username)) throw ApiException.conflict("Username is already taken");
        if (users.existsByEmail(email)) throw ApiException.conflict("Email is already registered");

        User user = new User(username, email, encoder.encode(r.password()), r.userType(), country);
        if (!users.save(user)) throw ApiException.conflict("Username or email is already registered");

        String code = otp.generate(username);
        return new SignupResponse("Registration successful. Verify the OTP to activate your account.",
                username, country, exposeOtp ? code : null);
    }

    public AuthResponse verifyOtp(OtpVerifyRequest r) {
        User user = users.findByUsername(r.username()).orElseThrow(() -> ApiException.notFound("User not found"));
        if (user.isVerified()) throw ApiException.badRequest("Account is already verified");
        otp.verify(user.getUsername(), r.otp());
        user.setVerified(true);
        return token(user);
    }

    public SignupResponse resendOtp(ResendOtpRequest r) {
        User user = users.findByUsername(r.username()).orElseThrow(() -> ApiException.notFound("User not found"));
        if (user.isVerified()) throw ApiException.badRequest("Account is already verified");
        String code = otp.generate(user.getUsername());
        return new SignupResponse("A new OTP has been generated.", user.getUsername(), user.getCountry(), exposeOtp ? code : null);
    }

    public AuthResponse login(LoginRequest r) {
        User user = users.findByUsernameOrEmail(r.username())
                .filter(u -> encoder.matches(r.password(), u.getPasswordHash()))
                .orElseThrow(() -> ApiException.unauthorized("Invalid username or password"));
        if (!user.isVerified()) throw ApiException.forbidden("Account not verified. Please verify the OTP first.");
        return token(user);
    }

    public User currentUser(String username) {
        return users.findByUsername(username).orElseThrow(() -> ApiException.unauthorized("User not found"));
    }

    private AuthResponse token(User u) {
        return new AuthResponse(jwt.generate(u.getUsername(), u.getUserType().name()), "Bearer",
                jwt.getExpirationSeconds(), u.getUsername(), u.getUserType().name());
    }
}
