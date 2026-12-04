package com.govschool.guidance.service;

import com.govschool.guidance.dto.LoginRequest;
import com.govschool.guidance.dto.LoginResponse;
import com.govschool.guidance.exception.AuthenticationFailedException;
import com.govschool.guidance.exception.TooManyAttemptsException;
import com.govschool.guidance.repository.AdminUserRepository;
import com.govschool.guidance.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {
    private static final int MAX_FAILURES = 5;
    private static final Duration WINDOW = Duration.ofMinutes(15);
    private record Attempt(int count, Instant since) {}

    private final AdminUserRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final String dummyHash;
    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

    public AuthService(AdminUserRepository repo, PasswordEncoder encoder, JwtService jwt) {
        this.repo = repo; this.encoder = encoder; this.jwt = jwt;
        this.dummyHash = encoder.encode("not-a-real-password");
    }

    public LoginResponse login(LoginRequest req) {
        String key = req.username().trim().toLowerCase(Locale.ROOT);
        checkLocked(key);
        var user = repo.findByUsername(req.username().trim());
        boolean ok;
        if (user.isPresent()) {
            ok = encoder.matches(req.password(), user.get().getPasswordHash());
        } else {
            encoder.matches(req.password(), dummyHash); // keeps timing similar for unknown usernames
            ok = false;
        }
        if (!ok) {
            attempts.merge(key, new Attempt(1, Instant.now()), (o, n) -> new Attempt(o.count() + 1, o.since()));
            throw new AuthenticationFailedException("Invalid username or password");
        }
        attempts.remove(key);
        var u = user.get();
        return new LoginResponse(jwt.generate(u.getUsername(), u.getRole()), u.getUsername(), u.getRole(),
                jwt.getExpirationMinutes());
    }

    private void checkLocked(String key) {
        Attempt a = attempts.get(key);
        if (a == null) return;
        if (a.since().plus(WINDOW).isBefore(Instant.now())) { attempts.remove(key); return; }
        if (a.count() >= MAX_FAILURES) {
            throw new TooManyAttemptsException("Too many failed attempts. Try again in 15 minutes.");
        }
    }
}
