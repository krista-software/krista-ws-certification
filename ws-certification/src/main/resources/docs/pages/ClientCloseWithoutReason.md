# Client Close Without Reason

## Overview

Tests client-initiated WebSocket close without a reason phrase.

## Request Details

| Property | Value |
|----------|-------|
| **Path Element** | `/clientCloseWithoutReason` |
| **Protocol** | WebSocket (WsProtocol) |
| **Authentication** | Not required |

## WebSocket Events Handled

| Event | Description |
|-------|-------------|
| `WsConnectionClosed` | Echoes close code without reason |

## Usage Example

```java
WebSocketContainer container = ContainerProvider.getWebSocketContainer();
URI uri = URI.create("ws://localhost:8765/extension/api/{routingId}/clientCloseWithoutReason");
try (Session session = container.connectToServer(MessageHandler.class, uri)) {
    session.close(new CloseReason(() -> 4444, null));
    // Connection closed with code 4444, empty reason
}
```

## Related Pages

- [Client Close With Reason](pages/ClientCloseWithReason.md)
- [Server Close Without Reason](pages/ServerCloseWithoutReason.md)
- [Home](../README.md)

