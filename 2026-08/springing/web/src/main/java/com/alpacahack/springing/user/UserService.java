package com.alpacahack.springing.user;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService implements UserDetailsService {
    private final ConcurrentMap<UUID, User> users = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, UUID> userIdsByName = new ConcurrentHashMap<>();
    private final PasswordEncoder passwordEncoder;

    public UserService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public synchronized Optional<User> register(String username, String password) {
        if (userIdsByName.containsKey(username)) {
            return Optional.empty();
        }

        UUID id;
        do {
            id = UUID.randomUUID();
        } while (users.containsKey(id));

        var user = new User(id, username, passwordEncoder.encode(password), "GUEST");
        users.put(id, user);
        userIdsByName.put(username, id);
        return Optional.of(user);
    }

    public List<User> findAll() {
        return users
                .values()
                .stream()
                .limit(30) // TODO: Make a proper pager
                .toList();
    }

    public Optional<User> changeRole(UUID userId, String role) {
        return Optional.ofNullable(users.computeIfPresent(userId,
                (id, user) -> new User(user.id(), user.username(), user.passwordHash(), role)));
    }

    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(userIdsByName.get(username)).map(users::get);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var user = findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("user not found"));
        return org.springframework.security.core.userdetails.User
                .withUsername(user.username())
                .password(user.passwordHash())
                .roles(user.role())
                .build();
    }
}
