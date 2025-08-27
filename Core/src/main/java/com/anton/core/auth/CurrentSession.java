package com.anton.core.auth;


import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.stereotype.Component;

@Component
public class CurrentSession {
    // Keep the current session atomically
    private final AtomicReference<Session> ref = new AtomicReference<>();

    public void set(Session s) { ref.set(s); }

    public void clear() { ref.set(null); }

    public boolean isPresent() { return ref.get() != null; }

    public Optional<Session> get() { return Optional.ofNullable(ref.get()); }

    public Session require() {
        Session s = ref.get();
        if (s == null) throw new IllegalStateException("Not logged in");
        return s;
    }
}
