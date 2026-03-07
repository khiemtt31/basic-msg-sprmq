package com.example.messagingrabbitmq.model;

import com.example.messagingrabbitmq.model.ChatMessageType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {

	private String sender;
	private String content;
	private ChatMessageType type;

}
