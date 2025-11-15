package com.example.ChatApp.Config;

        import com.example.ChatApp.Service.CustomUserDetailsService;
        import com.example.ChatApp.Service.JwtTokenProvider;
        import org.springframework.messaging.Message;
        import org.springframework.messaging.MessageChannel;
        import org.springframework.messaging.simp.stomp.StompCommand;
        import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
        import org.springframework.messaging.support.ChannelInterceptor;
        import org.springframework.messaging.support.MessageHeaderAccessor;
        import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
        import org.springframework.security.core.userdetails.UserDetails;
        import org.springframework.security.core.AuthenticationException; // Added for explicit exception handling

        import java.util.List;

// NOTE: This class is NOT a Spring component (@Component). It must be registered in WebSocketConfig.
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final JwtTokenProvider tokenProvider;
    private final CustomUserDetailsService customUserDetailsService;

    public WebSocketAuthInterceptor(JwtTokenProvider tokenProvider, CustomUserDetailsService customUserDetailsService) {
        this.tokenProvider = tokenProvider;
        this.customUserDetailsService = customUserDetailsService;
    }

    /**
     * Intercepts messages before they are sent to the channel.
     * We use this to authenticate the user during the initial CONNECT frame.
     */
    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        // 1. Check for the STOMP CONNECT command (initial handshake)
        if (StompCommand.CONNECT.equals(accessor.getCommand())) {

            String jwt = null;

            // Extract token from the 'Authorization' header (sent by client)
            List<String> authorizationHeaders = accessor.getNativeHeader("Authorization");

            if (authorizationHeaders != null && !authorizationHeaders.isEmpty()) {
                String fullToken = authorizationHeaders.get(0);
                if (fullToken.startsWith("Bearer ")) {
                    jwt = fullToken.substring(7); // Extract the token value
                }
            }

            try {
                // 2. Validate token and set authentication
                if (jwt != null && tokenProvider.validateToken(jwt)) {
                    String username = tokenProvider.getUsernameFromJWT(jwt);

                    // Load user details
                    UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);

                    // Create an authenticated token
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

                    // 3. Set the authenticated user principal on the WebSocket session
                    accessor.setUser(authentication);
                } else {
                    // Throw a specific exception if the token is present but invalid/expired
                    throw new AuthenticationException("Invalid or expired JWT for WebSocket connection.") {};
                }
            } catch (AuthenticationException e) {
                // Log error and allow processing to continue (the connection will likely fail the handshake)
                System.err.println("WebSocket Authentication Failed: " + e.getMessage());
            }
        }
        return message;
    }
}
