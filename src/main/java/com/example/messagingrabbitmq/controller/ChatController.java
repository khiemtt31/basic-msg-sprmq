package com.example.messagingrabbitmq.controller;

import com.example.messagingrabbitmq.dto.ChatMessageDto;
import com.example.messagingrabbitmq.service.ChatMessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class ChatController {

	private final ChatMessageService chatMessageService;

	@MessageMapping("/chat.sendMessage")
	public void sendMessage(@Payload @Valid ChatMessageDto message) {
		chatMessageService.handleSendMessage(message);
	}

	@MessageMapping("/chat.addUser")
	public void addUser(@Header("simpSessionId") String sessionId, @Payload @Valid ChatMessageDto message) {
		chatMessageService.handleJoin(sessionId, message);
	}

}
