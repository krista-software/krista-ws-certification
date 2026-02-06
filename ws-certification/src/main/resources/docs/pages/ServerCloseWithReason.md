# Server Close With Reason

## Overview

Tests server-initiated WebSocket close with a reason phrase.

## Request Details

| Property | Value |
|----------|-------|
| **Path Element** | `/serverCloseWithReason` |
| **Protocol** | WebSocket (WsProtocol) |
| **Authentication** | Not required |

## WebSocket Events Handled

| Event | Description |
|-------|-------------|
| `WsConnectionOpened` | Server closes with code 4444 and reason |

## Usage Example

```java
WebSocketContainer container = ContainerProvider.getWebSocketContainer();
URI uri = URI.create("ws://localhost:8765/extension/api/{routingId}/serverCloseWithReason");
try (Session session = container.connectToServer(MessageHandler.class, uri)) {
    // Connection closed by server with code 4444, reason "Server Close Reason"
}
```

## Related Pages

- [Server Close Without Reason](pages/ServerCloseWithoutReason.md)
- [Client Close With Reason](pages/ClientCloseWithReason.md)
- [Home](../README.md)

