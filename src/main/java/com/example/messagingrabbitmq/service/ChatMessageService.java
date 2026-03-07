package com.example.messagingrabbitmq.service;

import com.example.messagingrabbitmq.dto.ChatMessageDto;
import com.example.messagingrabbitmq.logic.ChatSessionLogic;
import com.example.messagingrabbitmq.model.ChatMessage;
import com.example.messagingrabbitmq.model.ChatMessageType;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.context.annotation.Lazy;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatMessageService {

	private static final String PUBLIC_TOPIC = "/topic/public";

	private final ChatSessionLogic sessionLogic;
	private final SimpMessagingTemplate messagingTemplate;
	private final ConcurrentMap<String, String> sessionUsers = new ConcurrentHashMap<>();

	public ChatMessageService(ChatSessionLogic sessionLogic, @Lazy SimpMessagingTemplate messagingTemplate) {
		this.sessionLogic = sessionLogic;
		this.messagingTemplate = messagingTemplate;
	}

	@Transactional
	public void registerConnection(String sessionId) {
		if (sessionId == null) {
			return;
		}
		sessionLogic.acquireConnection();
		sessionUsers.putIfAbsent(sessionId, "");
	}

	@Transactional
	public void handleJoin(String sessionId, ChatMessageDto message) {
		if (sessionId == null || message == null) {
			return;
		}
		sessionUsers.put(sessionId, message.getSender());
		ChatMessage systemMessage = sessionLogic.createSystemMessage(message.getSender(), ChatMessageType.JOIN);
		messagingTemplate.convertAndSend(PUBLIC_TOPIC, toDto(systemMessage));
	}

	@Transactional
	public void handleSendMessage(ChatMessageDto payload) {
		if (payload == null) {
			return;
		}
		ChatMessage chatMessage = toDomain(payload);
		messagingTemplate.convertAndSend(PUBLIC_TOPIC, toDto(chatMessage));
	}

	@Transactional
	public void handleDisconnect(String sessionId) {
		if (sessionId == null) {
			return;
		}
		String username = sessionUsers.remove(sessionId);
		if (username != null && !username.isBlank()) {
			ChatMessage systemMessage = sessionLogic.createSystemMessage(username, ChatMessageType.LEAVE);
			messagingTemplate.convertAndSend(PUBLIC_TOPIC, toDto(systemMessage));
		}
		sessionLogic.releaseConnection();
	}

	private ChatMessage toDomain(ChatMessageDto payload) {
		return ChatMessage.builder()
				.sender(payload.getSender())
				.content(payload.getContent())
				.type(payload.getType())
				.build();
	}

	private ChatMessageDto toDto(ChatMessage domain) {
		return ChatMessageDto.builder()
				.sender(domain.getSender())
				.content(domain.getContent())
				.type(domain.getType())
				.build();
	}

}
