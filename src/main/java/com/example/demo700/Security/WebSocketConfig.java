package com.example.demo700.Security;

import java.security.Principal;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;
import org.springframework.web.util.UriComponentsBuilder;

// ⚠️ adjust these imports to whatever your project's actual classes are:
import com.example.demo700.Security.JwtUtil;                  // your JWT utility
import com.example.demo700.Model.UserModels.User;             // your User entity
import com.example.demo700.Repositories.UserRepositories.UserRepository;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic", "/queue");
        registry.setApplicationDestinationPrefixes("/app");
        registry.setUserDestinationPrefix("/user");   // ✅ FIX 1
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {

        // SockJS endpoint — used by Flutter's StompConfig.sockJS
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .setHandshakeHandler(new DefaultHandshakeHandler() {
                    @Override
                    protected Principal determineUser(ServerHttpRequest request,
                                                       WebSocketHandler wsHandler,
                                                       Map<String, Object> attributes) {
                        String userId = extractUserIdFromHandshake(request);
                        return userId != null ? () -> userId : null;    // ✅ FIX 2
                    }
                })
                .withSockJS();

        // Raw WebSocket endpoint — used by native WebSocket clients
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .setHandshakeHandler(new DefaultHandshakeHandler() {
                    @Override
                    protected Principal determineUser(ServerHttpRequest request,
                                                       WebSocketHandler wsHandler,
                                                       Map<String, Object> attributes) {
                        String userId = extractUserIdFromHandshake(request);
                        return userId != null ? () -> userId : null;
                    }
                });

        // Legacy endpoint kept for compatibility
        registry.addEndpoint("/websocket")
                .setAllowedOriginPatterns("*")
                .setHandshakeHandler(new DefaultHandshakeHandler() {
                    @Override
                    protected Principal determineUser(ServerHttpRequest request,
                                                       WebSocketHandler wsHandler,
                                                       Map<String, Object> attributes) {
                        String userId = extractUserIdFromHandshake(request);
                        return userId != null ? () -> userId : null;
                    }
                });
    }

    /**
     * Reads the JWT from the handshake request (query string ?token=... or
     * the Authorization header), extracts the username, and resolves the
     * user's UUID.
     *
     * Why the UUID? Because NotificationServiceImpl calls
     *   messagingTemplate.convertAndSendToUser(userId, "/queue/notifications", n)
     * and Spring matches that `userId` against Principal.getName(). The
     * Principal name MUST equal the same user id string the service uses,
     * which is the MongoDB _id / UUID, NOT the username.
     */
    private String extractUserIdFromHandshake(ServerHttpRequest request) {
        try {
            // 1. Try query parameter (?token=...) — this is how Flutter's
            //    StompConfig.sockJS sends the token.
            String token = UriComponentsBuilder.fromUri(request.getURI())
                    .build().getQueryParams().getFirst("token");

            // 2. Fall back to the Authorization header.
            if (token == null || token.isEmpty()) {
                String auth = request.getHeaders().getFirst("Authorization");
                if (auth != null && auth.startsWith("Bearer ")) {
                    token = auth.substring(7);
                }
            }
            if (token == null || token.isEmpty()) return null;

            // 3. Decode the JWT and resolve the UUID.
            //
            // ⚠️ ADJUST the following two lines to your actual JwtUtil API:
            //    - jwtUtil.extractUsername(token) returns the `sub` claim.
            //    - Your User entity may store the user id under getId() or
            //      getIdString() etc. Use whatever your NotificationServiceImpl
            //      passes to convertAndSendToUser (that's the string we need).
            String username = jwtUtil.extractUsername(token);

            return userRepository.findByNameIgnoreCase(username)
                    .map(User::getId)
                    .orElse(null);

        } catch (Exception e) {
            // On any failure, return null. The connection still works but
            // convertAndSendToUser will silently drop user-addressed messages.
            return null;
        }
    }
}
