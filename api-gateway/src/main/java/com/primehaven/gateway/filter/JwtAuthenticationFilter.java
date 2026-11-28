package com.primehaven.gateway.filter;

import com.primehaven.gateway.util.JwtUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtUtils jwtUtils;

    private static final List<String> OPEN_API_ENDPOINTS = List.of(
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/validate",
            "/actuator"
    );

    public JwtAuthenticationFilter(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();
        HttpMethod method = request.getMethod();

        // 1. Allow public auth and actuator endpoints
        for (String openPath : OPEN_API_ENDPOINTS) {
            if (path.startsWith(openPath)) {
                return chain.filter(exchange);
            }
        }

        // 2. Allow public browsing of property listings (GET requests on /api/properties/**)
        if (HttpMethod.GET.equals(method) && path.startsWith("/api/properties")) {
            return chain.filter(exchange);
        }

        // 3. For all protected requests, verify JWT
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            logger.warn("Missing or malformed Authorization header for path: {}", path);
            return onError(exchange, "Missing or invalid Authorization header", HttpStatus.UNAUTHORIZED);
        }

        String token = authHeader.substring(7);
        if (!jwtUtils.validateToken(token)) {
            logger.warn("Invalid JWT token for path: {}", path);
            return onError(exchange, "JWT token expired or invalid", HttpStatus.UNAUTHORIZED);
        }

        String role = jwtUtils.extractRole(token);
        String username = jwtUtils.extractUsername(token);
        String email = jwtUtils.extractEmail(token);
        Long userId = jwtUtils.extractUserId(token);

        // 4. Role-based route authorization
        // Only AGENT or ADMIN can create, update, or delete property listings
        if (path.startsWith("/api/properties") && (HttpMethod.POST.equals(method) || HttpMethod.PUT.equals(method) || HttpMethod.DELETE.equals(method))) {
            if (!"ROLE_AGENT".equals(role) && !"ROLE_ADMIN".equals(role)) {
                logger.warn("Access denied: User {} with role {} attempted property modification", username, role);
                return onError(exchange, "Access denied: Listing modifications require AGENT or ADMIN privileges", HttpStatus.FORBIDDEN);
            }
        }

        // 5. Enrich request with authenticated user identity headers for downstream microservices
        ServerHttpRequest.Builder requestBuilder = exchange.getRequest().mutate();
        if (userId != null) {
            requestBuilder.header("X-User-Id", String.valueOf(userId));
        }
        if (email != null) {
            requestBuilder.header("X-User-Email", email);
        }
        if (role != null) {
            requestBuilder.header("X-User-Role", role);
        }
        if (username != null) {
            requestBuilder.header("X-Username", username);
        }

        return chain.filter(exchange.mutate().request(requestBuilder.build()).build());
    }

    private Mono<Void> onError(ServerWebExchange exchange, String err, HttpStatus httpStatus) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(httpStatus);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        String json = "{\"error\": \"" + err + "\", \"status\": " + httpStatus.value() + "}";
        DataBuffer buffer = response.bufferFactory().wrap(json.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -1; // Execute before route forwarding
    }
}
