package com.example.messagingrabbitmq.logic;

import com.example.messagingrabbitmq.exception.SessionLimitExceededException;
import com.example.messagingrabbitmq.model.ChatMessage;
import com.example.messagingrabbitmq.model.ChatMessageType;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@Component
public class ChatSessionLogic {

	private static final int SESSION_LIMIT = 100;

	private final AtomicInteger activeSessions = new AtomicInteger();

	@PostConstruct
	private void resetCounter() {
		activeSessions.set(0);
	}

	public void acquireConnection() {
		int currentSessions = activeSessions.incrementAndGet();
		if (currentSessions > SESSION_LIMIT) {
			activeSessions.decrementAndGet();
			throw new SessionLimitExceededException("Session limit reached. Please try again later.");
		}
	}

	public void releaseConnection() {
		activeSessions.updateAndGet(value -> value <= 0 ? 0 : value - 1);
	}

	public ChatMessage createSystemMessage(String username, ChatMessageType type) {
		String content;
		if (ChatMessageType.JOIN.equals(type)) {
			content = "User " + username + " joined the chat.";
		} else if (ChatMessageType.LEAVE.equals(type)) {
			content = "User " + username + " left the chat.";
		} else {
			content = "User " + username + " sent a system update.";
		}
		return ChatMessage.builder()
				.sender("System")
				.content(content)
				.type(type)
				.build();
	}

}
