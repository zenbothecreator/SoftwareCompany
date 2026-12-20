package com.example.softwarecompany.service;

import com.example.softwarecompany.config.AppProperties;
import com.example.softwarecompany.exception.AuthenticationException;
import com.example.softwarecompany.model.Client;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Service
public class AuthService {
    private final AppProperties properties;
    private final ClientService clientService;

    public AuthService(AppProperties properties, ClientService clientService) {
        this.properties = properties;
        this.clientService = clientService;
    }

    public void authenticateAdmin(String username, String password) {
        AppProperties.Admin admin = properties.admin();
        boolean ok = constantTimeEquals(admin.username(), username)
                & constantTimeEquals(admin.password(), password);
        if (!ok) {
            throw new AuthenticationException("Wrong username or password");
        }
    }

    public Client authenticateClient(String email, String password) {
        return clientService.authenticate(email, password);
    }

    private static boolean constantTimeEquals(String expected, String actual) {
        if (actual == null) {
            return false;
        }
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), actual.getBytes(StandardCharsets.UTF_8));
    }
}
