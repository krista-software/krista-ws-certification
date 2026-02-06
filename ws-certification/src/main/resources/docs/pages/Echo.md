# Echo

## Overview

The Echo API request echoes back any text or binary messages sent by the client.

## Request Details

| Property | Value |
|----------|-------|
| **Path Element** | `/echo` |
| **Protocol** | WebSocket (WsProtocol) |
| **Authentication** | Not required |

## WebSocket Events Handled

| Event | Description |
|-------|-------------|
| `WsTextMessageReceived` | Text message received - echoed back |
| `WsBinaryMessageReceived` | Binary message received - echoed back |

## Usage Example

```java
WebSocketContainer container = ContainerProvider.getWebSocketContainer();
URI uri = URI.create("ws://localhost:8765/extension/api/{routingId}/echo");
try (Session session = container.connectToServer(MessageHandler.class, uri)) {
    session.getBasicRemote().sendText("Hello, World!");
    session.getBasicRemote().sendBinary(ByteBuffer.wrap(new byte[]{0, 1, 2, 3, 4}));
}
```

## Features

- Text messages up to 64KB
- Binary messages up to 64KB
- Continuation frame support

## Related Pages

- [Client Ping Pong Auto](pages/ClientPingPongAuto.md)
- [Home](../README.md)

