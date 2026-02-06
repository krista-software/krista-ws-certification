# Server Close Without Reason

## Overview

Tests server-initiated WebSocket close without a reason phrase.

## Request Details

| Property | Value |
|----------|-------|
| **Path Element** | `/serverCloseWithoutReason` |
| **Protocol** | WebSocket (WsProtocol) |
| **Authentication** | Not required |

## WebSocket Events Handled

| Event | Description |
|-------|-------------|
| `WsConnectionOpened` | Server immediately closes with code 4444 |

## Usage Example

```java
WebSocketContainer container = ContainerProvider.getWebSocketContainer();
URI uri = URI.create("ws://localhost:8765/extension/api/{routingId}/serverCloseWithoutReason");
try (Session session = container.connectToServer(MessageHandler.class, uri)) {
    // Connection closed by server with code 4444
}
```

## Related Pages

- [Server Close With Reason](pages/ServerCloseWithReason.md)
- [Client Close Without Reason](pages/ClientCloseWithoutReason.md)
- [Home](../README.md)

