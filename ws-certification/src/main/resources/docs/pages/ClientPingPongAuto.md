# Client Ping Pong Auto

## Overview

Tests automatic pong response to client-initiated ping frames.

## Request Details

| Property | Value |
|----------|-------|
| **Path Element** | `/clientPingPongAuto` |
| **Protocol** | WebSocket (WsProtocol) |
| **Authentication** | Not required |

## WebSocket Events Handled

| Event | Description |
|-------|-------------|
| `WsPingReceived` | Ping received - automatic pong sent |

## Usage Example

```java
WebSocketContainer container = ContainerProvider.getWebSocketContainer();
URI uri = URI.create("ws://localhost:8765/extension/api/{routingId}/clientPingPongAuto");
try (Session session = container.connectToServer(MessageHandler.class, uri)) {
    session.getBasicRemote().sendPing(ByteBuffer.wrap(new byte[]{0, 1, 2, 3, 4}));
    // Pong is automatically sent back with same payload
}
```

## Related Pages

- [Client Ping Pong Manual](pages/ClientPingPongManual.md)
- [Server Ping Pong Manual](pages/ServerPingPongManual.md)
- [Home](../README.md)

