# 💬 RabbitMQ Chat App

A real-time chat app built with **Spring Boot**, **WebSocket/STOMP**, and **RabbitMQ**.

## ✨ Features

* ⚡ Instant messaging
* 👋 Join and leave notifications
* 👥 Up to 100 active users
* ✅ Message and username validation
* 🐇 RabbitMQ message broker

## 🔄 How It Works

1. Users connect through `/ws-chat`.
2. Messages are sent through RabbitMQ.
3. All connected users receive the message instantly.

> 🧠 Messages and sessions are stored only in memory, so they disappear after a restart.

## 📁 Structure

```text
com.example.messagingrabbitmq
├── config/        # WebSocket configuration
├── controller/    # Chat endpoints
├── dto/           # Request/response objects
├── interceptor/   # Connect/disconnect handling
├── logic/         # Session tracking
├── model/         # Domain models
└── service/       # Chat services
```

## 🚀 Run

1. Start RabbitMQ:

   ```bash
   docker-compose up -d
   ```

2. Run `MessagingRabbitmqApplication.java`.

3. Open http://localhost:8080/ in multiple browser tabs and start chatting.
