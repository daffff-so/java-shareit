package ru.practicum.shareit.user;

import org.springframework.stereotype.Repository;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryUserRepository implements UserRepository {
    private final Map<Long, User> users = new LinkedHashMap<>();
    private final AtomicLong ids = new AtomicLong();

    public User save(User user) {
        if (user.getId() == null) user.setId(ids.incrementAndGet());
        users.put(user.getId(), user);
        return user;
    }
    public Optional<User> findById(long id) { return Optional.ofNullable(users.get(id)); }
    public List<User> findAll() { return new ArrayList<>(users.values()); }
    public void deleteById(long id) { users.remove(id); }
    public boolean emailExists(String email, Long excludedId) {
        return users.values().stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(email) && !u.getId().equals(excludedId));
    }
}
