package com.saraha.ui.web.controller;

import com.saraha.auth.model.User;
import com.saraha.auth.service.AuthService;
import com.saraha.ui.web.HttpHelper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;

public class uthController implements HttpHandler {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (HttpHelper.handlePreflight(exchange)) {
            return;
        }

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {
            if ("POST".equalsIgnoreCase(method) && "/api/auth/register".equals(path)) {
                handleRegister(exchange);
            } else if ("POST".equalsIgnoreCase(method) && "/api/auth/login".equals(path)) {
                handleLogin(exchange);
            } else if ("DELETE".equalsIgnoreCase(method) && "/api/auth/delete".equals(path)) {
                handleDeleteAccount(exchange);
            } else {
                HttpHelper.sendErrorResponse(exchange, 404, "Endpoint not found");
            }
        } catch (IllegalArgumentException e) {
            HttpHelper.sendErrorResponse(exchange, 400, e.getMessage());
        } catch (Exception e) {
            HttpHelper.sendErrorResponse(exchange, 500, "Internal server error: " + e.getMessage());
        }
    }

    private void handleRegister(HttpExchange exchange) throws IOException {
        String body = HttpHelper.readRequestBody(exchange);
        AuthRequest request = HttpHelper.fromJson(body, AuthRequest.class);

        if (request == null || request.userName == null || request.pass == null) {
            HttpHelper.sendErrorResponse(exchange, 400, "userName and pass are required");
            return;
        }

        User createdUser = authService.register(request.userName, request.pass);
        if (createdUser == null) {
            HttpHelper.sendErrorResponse(exchange, 400, "Registration failed or username already exists");
            return;
        }

        AuthResponse response = new AuthResponse(createdUser.getUserId(), createdUser.getUserName());
        HttpHelper.sendJsonResponse(exchange, 201, response);
    }

    private void handleLogin(HttpExchange exchange) throws IOException {
        String body = HttpHelper.readRequestBody(exchange);
        AuthRequest request = HttpHelper.fromJson(body, AuthRequest.class);

        if (request == null || request.userName == null || request.pass == null) {
            HttpHelper.sendErrorResponse(exchange, 400, "userName and pass are required");
            return;
        }

        User user = authService.login(request.userName, request.pass);
        if (user == null) {
            HttpHelper.sendErrorResponse(exchange, 401, "Invalid username or password");
            return;
        }

        AuthResponse response = new AuthResponse(user.getUserId(), user.getUserName());
        HttpHelper.sendJsonResponse(exchange, 200, response);
    }

    private void handleDeleteAccount(HttpExchange exchange) throws IOException {
        String userId = HttpHelper.getQueryParam(exchange, "userId");
        if (userId == null || userId.trim().isEmpty()) {
            HttpHelper.sendErrorResponse(exchange, 400, "userId query parameter is required");
            return;
        }

        boolean deleted = authService.deleteAccount(userId);
        if (!deleted) {
            HttpHelper.sendErrorResponse(exchange, 404, "User not found");
            return;
        }

        HttpHelper.sendJsonResponse(exchange, 200, new StatusResponse("Account deleted successfully"));
    }

    // DTOs داخلية لـ Gson
    private static class AuthRequest {
        private String userName;
        private String pass;
    }

    private static class AuthResponse {
        private final String userId;
        private final String userName;

        public AuthResponse(String userId, String userName) {
            this.userId = userId;
            this.userName = userName;
        }
    }

    private static class StatusResponse {
        private final String message;

        public StatusResponse(String message) {
            this.message = message;
        }
    }
}