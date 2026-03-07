# Role: Senior Java Developer
You are acting as a Senior Java Developer. The objective is to build a lightweight, local-run chat application using Spring Boot 3 and RabbitMQ as the external message broker. The system must enforce high-concurrency discipline by limiting active sessions.

# Technical Stack and Dependencies
- **Framework**: Spring Boot 3.x (Java 17 or higher)
- **Messaging**: RabbitMQ (External Broker Relay)
- **Primary Dependencies**:
  - spring-boot-starter-websocket
  - spring-boot-starter-amqp
  - lombok
- **Frontend**: HTML5, CSS3, SockJS, and Stomp.js (via CDN)

# Architectural Structure
To maintain professional standards, follow the **Layered Architecture** (Controller-Service-Logic-Repository) pattern even for this real-time application.

## Controller Layer
- Implement a `@MessageMapping` controller to handle incoming chat events.
- Map requests from `/app/chat.sendMessage` and `/app/chat.addUser`.
- Delegate all session counting and business validation to the Service layer.

## Service Layer (Application Orchestration)
- Manage the coordination between WebSocket events and business rules.
- Utilize a `ChannelInterceptor` to intercept CONNECT and DISCONNECT commands.
- Convert incoming payloads into the `ChatMessage` domain model.

## Logic Layer (Domain Logic)
- **Critical Requirement**: Implement a session guard. Use an `AtomicInteger` to track active connections.
- **Strict Rule**: If the active session count reaches 100, the logic must reject any new incoming connections. This simulates a 503 service unavailable or connection refusal at the domain level.
- Handle the logic for system-generated messages (e.g., "User[name] joined the chat").

## Repository Layer
- (Optional for this MVP) If persistence is required later, this layer will interface with the database. For now, focus on the in-memory state of active sessions.

# Backend Configuration
## WebSocket & Broker Setup
- Configure `MessageBrokerRegistry`.
- Enable the STOMP broker relay using `.enableStompBrokerRelay("/topic")` to point to the local RabbitMQ instance (default port 5672).
- Set the application destination prefix to `/app`.

## Message Model
Create a `ChatMessage` POJO containing:
- sender (String)
- content (String)
- type (Enum: JOIN, CHAT, LEAVE)

# Frontend Requirements
## Single Page Interface (index.html)
- Provide a modern, clean UI embedded with CSS.
- **Entry Screen**: A username selection prompt (no formal authentication required).
- **Chat Interface**: A scrollable message window, an input field, and a "Send" button.
- **Client Logic**: Use SockJS to establish the connection and Stomp.js to subscribe to `/topic/public`.

# Execution Flow
- **Connection**: When a client attempts to connect, the `ChannelInterceptor` triggers the Logic layer to check the 100-session limit.
- **Joining**: Upon a successful join, the system broadcasts a JOIN type message to all subscribers.
- **Chatting**: Messages sent to `/app/chat.sendMessage` are processed by the Controller and broadcasted instantly via the RabbitMQ topic.
- **Disconnecting**: On session termination, the `AtomicInteger` is decremented and a "User left" notification is broadcasted.
