## Overview

The Spring Boot application implements the layered chat system described in `code-convention.md` and `application.md`. Incoming WebSocket requests never touch persistence directly — they flow through Controller → Service → Logic → (optional) Repository — ensuring high cohesion and low coupling. RabbitMQ is used as the STOMP broker relay, and the UI is delivered as a static HTML page under `src/main/resources/static/index.html`.

## Layered Flow

1. **Controller Layer (`ChatController`)**
   - Maps STOMP destinations `/app/chat.sendMessage` and `/app/chat.addUser`.
   - Validates payloads with `@Valid` DTOs (`ChatMessageDto`) so malformed messages are rejected before service orchestration.
   - Delegates every action to `ChatMessageService`.

2. **Service Layer (`ChatMessageService`)**
   - Coordinates chat actions with transactional boundaries.
   - `registerConnection` is triggered by the `ChatChannelInterceptor` on `CONNECT` to reserve a slot via `ChatSessionLogic`.
   - `handleJoin` persists the session-to-user mapping, generates a system JOIN message, and publishes it over `/topic/public`.
   - `handleSendMessage` converts a DTO to the `ChatMessage` domain model and broadcasts it through `SimpMessagingTemplate`.
   - `handleDisconnect` removes the session, sends a LEAVE system message if needed, and releases the slot in `ChatSessionLogic`.

3. **Logic Layer (`ChatSessionLogic`)**
   - Maintains an `AtomicInteger` counter of active sessions capped at 100. If the limit is exceeded it throws `SessionLimitExceededException`, which is converted to a 503 by the global handler.
   - Builds join/leave system `ChatMessage` instances, keeping the Service thin.

4. **Interception (`ChatChannelInterceptor`)**
   - Registered in `WebSocketConfig`.
   - Intercepts STOMP CONNECT/DISCONNECT commands and calls `registerConnection`/`handleDisconnect` on the service.

5. **Configuration (`WebSocketConfig`)**
   - Enables `@EnableWebSocketMessageBroker`, exposes `/ws-chat` with SockJS, and configures the STOMP broker relay via RabbitMQ credentials.
   - Hooks the `ChatChannelInterceptor` into the inbound channel.

6. **Exception Handling (`GlobalExceptionHandler`)**
   - Converts `SessionLimitExceededException` to HTTP 503 with the message.
   - Adds validation failure mapping for DTO input violations.

## Frontend Flow (`src/main/resources/static/index.html`)

- Loads SockJS and Stomp.js from CDNs and connects to `/ws-chat`.
- Keeps the UI split between the welcome panel (username entry) and the chat panel (message feed/form).
- Sends a `JOIN` payload when a user connects and broadcasts typed messages as `CHAT`.
- Subscribes to `/topic/public` and appends each message to the scrollable feed, styling JOIN/LEAVE notices as system events.
- Restricts sessions to 100 indirectly by relying on backend 503 responses; the frontend surfaces the error banner (`#error-alert`) when the connection callback returns an error.

## Data Model

- `ChatMessageDto` carries `sender`, `content`, and `type` (`JOIN`, `CHAT`, `LEAVE`) with validation annotations.
- `ChatMessage` mirrors the DTO but is used by the logic/service layers for domain-level handling and broadcasting.

## Configuration

- `application.properties` contains only RabbitMQ connection properties since the flow is entirely in-memory and the broker defines persistence.

## Summary

The request pipeline ensures DTO validation at the controller, transactional state and session guard enforcement in the service, and centralized logic for message creation and session counting. RabbitMQ STOMP relay and the modern SPA front-end deliver the chat experience, while `logic-flow.md` documents the reasoning for each layer. Continuous session limiting, messaging, and STOMP interception are orchestrated to keep the layered architecture intact without exposing Entities directly to clients.
