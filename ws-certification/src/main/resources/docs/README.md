# WS Certification Extension

## Overview

The **WS Certification Extension** is a WebSocket protocol testing and certification harness designed for the Krista SDK ecosystem. It provides a comprehensive suite of WebSocket API endpoints for testing various WebSocket scenarios including message echoing, ping/pong handling, connection management, and authentication.

## Key Features

- **Echo Operations**: Test text and binary message echoing with support for large frames and continuation frames
- **Ping/Pong Handling**: Automatic and manual ping/pong response testing
- **Connection Management**: Client and server-initiated close operations with custom close codes and reasons
- **Protocol Handling**: WebSocket subprotocol negotiation and custom header handling
- **Authentication**: Request authentication verification using custom authentication schemes

## Extension Details

| Property | Value |
|----------|-------|
| **Name** | WS Certification |
| **Version** | 3.5.7 |
| **Domain** | SDK |
| **Ecosystem** | Krista |
| **Protocol** | WebSocket (WsProtocol) |
| **Java Version** | 21 |

## Quick Start

1. Configure the extension with your account email
2. Connect to the WebSocket endpoint using the appropriate path element
3. Send and receive WebSocket messages according to the API specification

## Documentation Structure

### Getting Started
- [Extension Configuration](pages/ExtensionConfiguration.md) - Configure the extension settings
- [Authentication](pages/Authentication.md) - Authentication setup and verification

### Echo Operations
- [Echo](pages/Echo.md) - Echo text and binary messages

### Ping/Pong Operations
- [Client Ping Pong Auto](pages/ClientPingPongAuto.md) - Automatic pong response to client ping
- [Client Ping Pong Manual](pages/ClientPingPongManual.md) - Manual pong response with echo
- [Server Ping Pong Manual](pages/ServerPingPongManual.md) - Server-initiated ping

### Close Operations
- [Client Close Without Reason](pages/ClientCloseWithoutReason.md) - Client-initiated close without reason
- [Client Close With Reason](pages/ClientCloseWithReason.md) - Client-initiated close with reason
- [Server Close Without Reason](pages/ServerCloseWithoutReason.md) - Server-initiated close without reason
- [Server Close With Reason](pages/ServerCloseWithReason.md) - Server-initiated close with reason

### Connection Management
- [Open With Extra Sub Path](pages/OpenWithExtraSubPath.md) - Handle connections with extra sub-paths
- [Reject With HTTP](pages/RejectWithHttp.md) - Reject WebSocket upgrade with HTTP response

### Protocol Handling
- [Accept With Headers](pages/AcceptWithHeaders.md) - Accept connection with custom headers
- [Accept Protocol](pages/AcceptProtocol.md) - Accept connection with subprotocol
- [Accept Invalid Protocol](pages/AcceptInvalidProtocol.md) - Test invalid protocol handling

### Authentication
- [Authentication Request](pages/AuthenticationRequest.md) - Verify authentication credentials

## WebSocket Events

The extension handles the following WebSocket events:

| Event Type | Description |
|------------|-------------|
| `WsConnectionUpgradeRequest` | Initial HTTP upgrade request |
| `WsConnectionOpened` | Connection successfully established |
| `WsTextMessageReceived` | Text message received from client |
| `WsBinaryMessageReceived` | Binary message received from client |
| `WsPingReceived` | Ping frame received from client |
| `WsPongReceived` | Pong frame received from client |
| `WsConnectionClosed` | Connection closed |

## Related Resources

- [Architecture Documentation](../docs/Architecture.md)
- [Krista SDK Documentation](https://docs.krista.app)

