package com.example.messagingrabbitmq.dto;

import com.example.messagingrabbitmq.model.ChatMessageType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageDto {

	@NotBlank
	private String sender;

	private String content;

	@NotNull
	private ChatMessageType type;

}
