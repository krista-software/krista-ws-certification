# Client Ping Pong Manual

## Overview

Tests manual pong response to client-initiated ping frames with additional echo.

## Request Details

| Property | Value |
|----------|-------|
| **Path Element** | `/clientPingPongManual` |
| **Protocol** | WebSocket (WsProtocol) |
| **Authentication** | Not required |

## WebSocket Events Handled

| Event | Description |
|-------|-------------|
| `WsPingReceived` | Ping received - manual pong sent + binary echo |

## Usage Example

```java
WebSocketContainer container = ContainerProvider.getWebSocketContainer();
URI uri = URI.create("ws://localhost:8765/extension/api/{routingId}/clientPingPongManual");
try (Session session = container.connectToServer(MessageHandler.class, uri)) {
    session.getBasicRemote().sendPing(ByteBuffer.wrap(new byte[]{0, 1, 2, 3, 4}));
    // Receives: pong + binary message with same payload
}
```

## Related Pages

- [Client Ping Pong Auto](pages/ClientPingPongAuto.md)
- [Server Ping Pong Manual](pages/ServerPingPongManual.md)
- [Home](../README.md)

