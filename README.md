# Messaging RabbitMQ Chat Application

A real-time, event-driven chat application built with Spring Boot, WebSockets (STOMP), and RabbitMQ as a Message Broker.

## 🚀 Key Features

*   **Real-time Messaging**: Instant message broadcasting using the Pub/Sub model via RabbitMQ.
*   **Presence Tracking**: Automatic "Join" and "Leave" system notifications.
*   **Session Management**: 
    *   Tracks active user sessions in memory.
    *   Enforces a session limit (max 100 concurrent connections).
*   **Connection Interceptor**: Uses a custom channel interceptor to catch `CONNECT` and `DISCONNECT` events before they reach the controller.
*   **RabbitMQ Integration**: Uses the STOMP Broker Relay to delegate message handling to a dedicated RabbitMQ instance.
*   **Input Validation**: Strict validation for message payloads and sender names using `jakarta.validation`.

## 🏗️ Project Structure

```text
com.example.messagingrabbitmq
├── config/              # WebSocket & STOMP configuration
├── controller/          # Message routing and exception handling
├── dto/                 # Data Transfer Objects for JSON communication
├── exception/           # Custom business exceptions (e.g., SessionLimit)
├── interceptor/         # STOMP header processing (Connection/Disconnection)
├── logic/               # Core business logic and counters
├── model/               # Domain models
└── service/             # Main application services
```

### Component Breakdown
*   **`WebSocketConfig`**: Configures the STOMP endpoint (`/ws-chat`) and the RabbitMQ relay.
*   **`ChatChannelInterceptor`**: Intercepts STOMP frames to handle session lifecycle management.
*   **`ChatSessionLogic`**: Manages the atomic counter for active sessions and creates system-level messages.
*   **`ChatMessageService`**: Coordinates message broadcasting and maintains the local session-to-username mapping.

## 💾 Storage Policy

> [!IMPORTANT]
> **Ephemeral Storage (RAM Only)**
> This application is designed for real-time delivery. 
> - **Messages** are not stored in any database; they are broadcast and immediately discarded by the server. 
> - **Session Data** is stored in volatile memory (`ConcurrentHashMap`) and is lost when the application restarts or the user disconnects.

## 🛠️ Infrastructure

The application environment is managed via Docker Compose:
*   **RabbitMQ 4.x**: Primary message broker with `rabbitmq_stomp` and `rabbitmq_management` plugins enabled.
*   **PostgreSQL**: Configured in infrastructure but currently **idle** (reserved for future persistence features).

## 🚦 Getting Started

1.  **Start Infrastructure**:
    ```bash
    docker-compose up -d
    ```
2.  **Run Application**:
    Execute `MessagingRabbitmqApplication.java`.
3.  **Access Chat**:
    Open [http://localhost:8080/](http://localhost:8080/) in multiple browser tabs to simulate chat participants.

---

*Note: This project serves as a foundation for scalable, real-time systems using professional message brokers.*
A real-time, event-driven chat application built with Spring Boot, WebSockets (STOMP), and RabbitMQ as a Message Broker.

## 🚀 Key Features

*   **Real-time Messaging**: Instant message broadcasting using the Pub/Sub model via RabbitMQ.
*   **Presence Tracking**: Automatic "Join" and "Leave" system notifications.
*   **Session Management**: 
    *   Tracks active user sessions in memory.
    *   Enforces a session limit (max 100 concurrent connections).
*   **Connection Interceptor**: Uses a custom channel interceptor to catch `CONNECT` and `DISCONNECT` events before they reach the controller.
*   **RabbitMQ Integration**: Uses the STOMP Broker Relay to delegate message handling to a dedicated RabbitMQ instance.
*   **Input Validation**: Strict validation for message payloads and sender names using `jakarta.validation`.

## 🏗️ Project Structure

```text
com.example.messagingrabbitmq
├── config/              # WebSocket & STOMP configuration
├── controller/          # Message routing and exception handling
├── dto/                 # Data Transfer Objects for JSON communication
├── exception/           # Custom business exceptions (e.g., SessionLimit)
├── interceptor/         # STOMP header processing (Connection/Disconnection)
├── logic/               # Core business logic and counters
├── model/               # Domain models
└── service/             # Main application services
```

### Component Breakdown
*   **`WebSocketConfig`**: Configures the STOMP endpoint (`/ws-chat`) and the RabbitMQ relay.
*   **`ChatChannelInterceptor`**: Intercepts STOMP frames to handle session lifecycle management.
*   **`ChatSessionLogic`**: Manages the atomic counter for active sessions and creates system-level messages.
*   **`ChatMessageService`**: Coordinates message broadcasting and maintains the local session-to-username mapping.

## 💾 Storage Policy

> [!IMPORTANT]
> **Ephemeral Storage (RAM Only)**
> This application is designed for real-time delivery. 
> - **Messages** are not stored in any database; they are broadcast and immediately discarded by the server. 
> - **Session Data** is stored in volatile memory (`ConcurrentHashMap`) and is lost when the application restarts or the user disconnects.

## 🛠️ Infrastructure

The application environment is managed via Docker Compose:
*   **RabbitMQ 4.x**: Primary message broker with `rabbitmq_stomp` and `rabbitmq_management` plugins enabled.

## 🚦 Getting Started

1.  **Start Infrastructure**:
    ```bash
    docker-compose up -d
    ```
2.  **Run Application**:
    Execute `MessagingRabbitmqApplication.java`.
3.  **Access Chat**:
    Open [http://localhost:8080/](http://localhost:8080/) in multiple browser tabs to simulate chat participants.

---

*Note: This project serves as a foundation for scalable, real-time systems using professional message brokers.*
