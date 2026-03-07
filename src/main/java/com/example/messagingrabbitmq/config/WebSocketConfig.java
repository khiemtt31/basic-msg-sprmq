package com.example.messagingrabbitmq.config;

import com.example.messagingrabbitmq.interceptor.ChatChannelInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

	private final ChatChannelInterceptor chatChannelInterceptor;

	@Value("${spring.rabbitmq.host:localhost}")
	private String relayHost;

	@Value("${spring.rabbitmq.stomp.port:61613}")
	private int relayPort;

	@Value("${spring.rabbitmq.username:guest}")
	private String relayUsername;

	@Value("${spring.rabbitmq.password:guest}")
	private String relayPassword;

	@Override
	public void registerStompEndpoints(StompEndpointRegistry registry) {
		registry.addEndpoint("/ws-chat")
				.setAllowedOriginPatterns("*")
				.withSockJS();
	}

	@Override
	public void configureMessageBroker(MessageBrokerRegistry registry) {
		registry.setApplicationDestinationPrefixes("/app");
		registry.enableStompBrokerRelay("/topic")
				.setRelayHost(relayHost)
				.setRelayPort(relayPort)
				.setClientLogin(relayUsername)
				.setClientPasscode(relayPassword);
	}

	@Override
	public void configureClientInboundChannel(ChannelRegistration registration) {
		registration.interceptors(chatChannelInterceptor);
	}

}
