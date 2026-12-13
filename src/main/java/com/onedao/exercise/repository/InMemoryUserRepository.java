package com.onedao.exercise.repository;

import com.onedao.exercise.model.User;
import org.springframework.stereotype.Repository;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Thread-safe in-memory user store, keyed by lower-cased username and email. */
@Repository
public class InMemoryUserRepository {
    private final Map<String, User> byUsername = new ConcurrentHashMap<>();
    private final Map<String, String> emailToUsername = new ConcurrentHashMap<>();

    private static String key(String s) { return s.trim().toLowerCase(Locale.ROOT); }

    public synchronized boolean save(User user) {
        String u = key(user.getUsername()), e = key(user.getEmail());
        if (byUsername.containsKey(u) || emailToUsername.containsKey(e)) return false;
        byUsername.put(u, user);
        emailToUsername.put(e, u);
        return true;
    }

    public boolean existsByUsername(String username) { return byUsername.containsKey(key(username)); }
    public boolean existsByEmail(String email) { return emailToUsername.containsKey(key(email)); }

    public Optional<User> findByUsername(String username) {
        return username == null ? Optional.empty() : Optional.ofNullable(byUsername.get(key(username)));
    }

    public Optional<User> findByUsernameOrEmail(String login) {
        if (login == null) return Optional.empty();
        String k = key(login);
        String u = emailToUsername.getOrDefault(k, k);
        return Optional.ofNullable(byUsername.get(u));
    }
}
