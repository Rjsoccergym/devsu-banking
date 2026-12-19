package com.devsu.customer.infrastructure.configuration;

import com.devsu.customer.application.port.out.PasswordHasherPort;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Component
public class PasswordHasherAdapter implements PasswordHasherPort {

    private final BCryptPasswordEncoder passwordEncoder;

    public PasswordHasherAdapter() {
        this.passwordEncoder = new BCryptPasswordEncoder(12);
    }

    @Override
    public String hash(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }
}
