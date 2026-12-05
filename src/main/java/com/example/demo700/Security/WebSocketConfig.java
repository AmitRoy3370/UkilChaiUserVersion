package com.example.demo700.Security;

import java.security.Principal;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;
import org.springframework.web.util.UriComponentsBuilder;

import com.example.demo700.Model.UserModels.User;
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
        registry.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {

        // ✅ SINGLE registration for /ws — SockJS transport.
        //    Flutter uses StompConfig.sockJS, so this is the endpoint it hits.
        //    Registering /ws a second time (without .withSockJS()) causes Spring
        //    to overwrite the handler, and convertAndSendToUser(uuid, ...) then
        //    silently drops messages because the user session registry can't
        //    map the Principal to the active SockJS session.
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
                })
                .withSockJS();

        // ✅ Legacy endpoint, kept for backward compatibility.
        //    No SockJS, no duplicate of /ws.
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

    private String extractUserIdFromHandshake(ServerHttpRequest request) {
        try {
            String token = UriComponentsBuilder.fromUri(request.getURI())
                    .build().getQueryParams().getFirst("token");

            if (token == null || token.isEmpty()) {
                String auth = request.getHeaders().getFirst("Authorization");
                if (auth != null && auth.startsWith("Bearer ")) {
                    token = auth.substring(7);
                }
            }
            if (token == null || token.isEmpty()) return null;

            String username = jwtUtil.extractUsername(token);
            User user = userRepository.findByNameIgnoreCase(username);
            return user != null ? user.getId() : null;

        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
                StompHeaderAccessor accessor =
                        MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
                if (accessor != null
                        && StompCommand.CONNECT.equals(accessor.getCommand())) {
                    String auth = accessor.getFirstNativeHeader("Authorization");
                    if (auth != null && auth.startsWith("Bearer ")) {
                        String token = auth.substring(7);
                        try {
                            String username = jwtUtil.extractUsername(token);
                            User user = userRepository.findByNameIgnoreCase(username);
                            if (user != null) {
                                // Principal.getName() == user UUID, so
                                // convertAndSendToUser(uuid, "/queue/notifications", ...)
                                // will route to this session.
                                accessor.setUser(() -> user.getId());
                                System.out.println(
                                        "🔑 [interceptor] principal set to = " + user.getId());
                            } else {
                                System.out.println(
                                        "🔑 [interceptor] user lookup returned null for "
                                                + username);
                            }
                        } catch (Exception e) {
                            System.out.println("🔑 [interceptor] error: " + e.getMessage());
                        }
                    } else {
                        System.out.println(
                                "🔑 [interceptor] CONNECT has no Authorization header");
                    }
                }
                return message;
            }
        });
    }
}
