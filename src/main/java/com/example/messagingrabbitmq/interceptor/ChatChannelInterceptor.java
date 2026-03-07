package com.example.messagingrabbitmq.interceptor;

import com.example.messagingrabbitmq.service.ChatMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ChatChannelInterceptor implements ChannelInterceptor {

	private final ChatMessageService chatMessageService;

	@Override
	public Message<?> preSend(Message<?> message, MessageChannel channel) {
		StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
		if (accessor == null) {
			return message;
		}
		String sessionId = accessor.getSessionId();
		StompCommand command = accessor.getCommand();
		if (StompCommand.CONNECT.equals(command)) {
			chatMessageService.registerConnection(sessionId);
		} else if (StompCommand.DISCONNECT.equals(command)) {
			chatMessageService.handleDisconnect(sessionId);
		}
		return message;
	}

}
