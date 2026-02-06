# Open With Extra Sub Path

## Overview

Tests handling of WebSocket connections with extra sub-paths in the URL.

## Request Details

| Property | Value |
|----------|-------|
| **Path Element** | `/openWithExtraSubPath` |
| **Protocol** | WebSocket (WsProtocol) |
| **Authentication** | Not required |

## WebSocket Events Handled

| Event | Description |
|-------|-------------|
| `WsConnectionOpened` | Echoes the full request path |

## Usage Example

```java
WebSocketContainer container = ContainerProvider.getWebSocketContainer();
URI uri = URI.create("ws://localhost:8765/extension/api/{routingId}/openWithExtraSubPath/dummy?abc=def");
try (Session session = container.connectToServer(MessageHandler.class, uri)) {
    // Receives: "/openWithExtraSubPath/dummy?abc=def"
}
```

## Supported Paths

- `/openWithExtraSubPath` - Returns "/openWithExtraSubPath"
- `/openWithExtraSubPath/` - Returns "/openWithExtraSubPath/"
- `/openWithExtraSubPath/subpath` - Returns "/openWithExtraSubPath/subpath"
- `/openWithExtraSubPath/subpath?query=value` - Returns full path with query

## Related Pages

- [Accept With Headers](pages/AcceptWithHeaders.md)
- [Home](../README.md)

