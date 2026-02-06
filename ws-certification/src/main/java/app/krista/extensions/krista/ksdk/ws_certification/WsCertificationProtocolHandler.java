/*
 * Ws Certification Extension for Krista
 * Copyright (C) 2025 Krista Software
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>. 
 */

package app.krista.extensions.krista.ksdk.ws_certification;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.inject.Inject;
import app.krista.extension.impl.anno.ApiRequest;
import app.krista.extension.request.ProtoRequest;
import app.krista.extension.request.ProtoResponse;
import app.krista.extension.request.protos.http.HttpResponses;
import app.krista.extension.request.protos.ws.*;
import app.krista.ksdk.context.AuthorizationContext;
import org.jvnet.hk2.annotations.Service;

@Service
public final class WsCertificationProtocolHandler {

    private final AuthorizationContext authorizationContext;

    @Inject
    public WsCertificationProtocolHandler(AuthorizationContext authorizationContext) {
        this.authorizationContext = authorizationContext;
    }

    @ApiRequest(pathElement = "echo", protocol = WsProtocol.PROTOCOL_NAME)
    public ProtoResponse echo(ProtoRequest request) throws IOException {
        WsEvent event = (WsEvent) request;
        if (event instanceof WsConnectionUpgradeRequest) {
            event.getConnection().accept();
        } else if (event instanceof WsBinaryMessageReceived) {
            WsBinaryMessageReceived messageReceived = (WsBinaryMessageReceived) event;
            event.getResponseWriter().writeResponse(messageReceived.getInputStream());
        } else if (event instanceof WsTextMessageReceived) {
            WsTextMessageReceived messageReceived = (WsTextMessageReceived) event;
            event.getResponseWriter().writeResponse(messageReceived.getReader());
        }
        return null;
    }

    @ApiRequest(pathElement = "clientPingPongAuto", protocol = WsProtocol.PROTOCOL_NAME)
    public ProtoResponse clientPingPongAuto(ProtoRequest request) throws IOException {
        WsEvent event = (WsEvent) request;
        if (event instanceof WsConnectionUpgradeRequest) {
            event.getConnection().accept();
        } else if (event instanceof WsConnectionOpened) {
            event.getConnection().setAutoPong(true); // default setting
        }
        return null;
    }

    @ApiRequest(pathElement = "clientPingPongManual", protocol = WsProtocol.PROTOCOL_NAME)
    public ProtoResponse clientPingPongManual(ProtoRequest request) throws IOException {
        WsEvent event = (WsEvent) request;
        if (event instanceof WsConnectionUpgradeRequest) {
            event.getConnection().accept();
        } else if (event instanceof WsConnectionOpened) {
            event.getConnection().setAutoPong(false); // non-default setting
        } else if (event instanceof WsPingReceived) {
            WsPingReceived messageReceived = (WsPingReceived) event;
            event.getConnection().pong(messageReceived.getApplicationData());
            event.getResponseWriter().writeResponse(messageReceived.getApplicationData());
        }
        return null;
    }

    @ApiRequest(pathElement = "serverPingPongManual", protocol = WsProtocol.PROTOCOL_NAME)
    public ProtoResponse serverPingPongManual(ProtoRequest request) throws IOException {
        WsEvent event = (WsEvent) request;
        if (event instanceof WsConnectionUpgradeRequest) {
            event.getConnection().accept();
        } else if (event instanceof WsConnectionOpened) {
            event.getConnection().setAutoPing(0); // default setting
            event.getConnection().ping("manual ping!");
        } else if (event instanceof WsPongReceived) {
            WsPongReceived messageReceived = (WsPongReceived) event;
            event.getResponseWriter().writeResponse(messageReceived.getApplicationData());
        }
        return null;
    }

    @ApiRequest(pathElement = "clientCloseWithoutReason", protocol = WsProtocol.PROTOCOL_NAME)
    public ProtoResponse clientCloseWithoutReason(ProtoRequest request) throws IOException {
        WsEvent event = (WsEvent) request;
        if (event instanceof WsConnectionUpgradeRequest) {
            event.getConnection().accept();
        } else if (event instanceof WsConnectionClosed) {
            WsConnectionClosed closed = (WsConnectionClosed) event;
            event.getResponseWriter().writeResponse(closed.getCloseCode() + "");
            event.getConnection().close(1000);
        }
        return null;
    }

    @ApiRequest(pathElement = "serverCloseWithoutReason", protocol = WsProtocol.PROTOCOL_NAME)
    public ProtoResponse serverCloseWithoutReason(ProtoRequest request) throws IOException {
        WsEvent event = (WsEvent) request;
        if (event instanceof WsConnectionUpgradeRequest) {
            event.getConnection().accept();
        } else if (event instanceof WsConnectionOpened) {
            event.getConnection().close(4444);
        }
        return null;
    }

    @ApiRequest(pathElement = "clientCloseWithReason", protocol = WsProtocol.PROTOCOL_NAME)
    public ProtoResponse clientCloseWithReason(ProtoRequest request) throws IOException {
        WsEvent event = (WsEvent) request;
        if (event instanceof WsConnectionUpgradeRequest) {
            event.getConnection().accept();
        } else if (event instanceof WsConnectionClosed) {
            WsConnectionClosed closed = (WsConnectionClosed) event;
            event.getResponseWriter().writeResponse(closed.getReasonPhrase());
            event.getConnection().close(1000);
        }
        return null;
    }

    @ApiRequest(pathElement = "serverCloseWithReason", protocol = WsProtocol.PROTOCOL_NAME)
    public ProtoResponse serverCloseWithReason(ProtoRequest request) throws IOException {
        WsEvent event = (WsEvent) request;
        if (event instanceof WsConnectionUpgradeRequest) {
            event.getConnection().accept();
        } else if (event instanceof WsConnectionOpened) {
            event.getConnection().close(4444, "Server Close Reason");
        }
        return null;
    }

    @ApiRequest(pathElement = "openWithExtraSubPath", protocol = WsProtocol.PROTOCOL_NAME)
    public ProtoResponse openWithExtraSubPath(ProtoRequest request) throws IOException {
        WsEvent event = (WsEvent) request;
        if (event instanceof WsConnectionUpgradeRequest) {
            event.getConnection().accept();
        } else if (event instanceof WsConnectionOpened) {
            event.getResponseWriter().writeResponse(event.getConnection().getRequestURI().toString());
        }
        return null;
    }

    @ApiRequest(pathElement = "rejectWithHttp", protocol = WsProtocol.PROTOCOL_NAME)
    public ProtoResponse reject(ProtoRequest request) throws IOException {
        WsEvent event = (WsEvent) request;
        if (event instanceof WsConnectionUpgradeRequest) {
            event.getConnection().reject(HttpResponses.createResponse(444, "Secret!"));
        }
        return null;
    }

    @ApiRequest(pathElement = "acceptWithHeaders", protocol = WsProtocol.PROTOCOL_NAME)
    public ProtoResponse acceptWithHeaders(ProtoRequest request) throws IOException {
        WsEvent event = (WsEvent) request;
        if (event instanceof WsConnectionUpgradeRequest) {
            Map<String, String> additionalHeaders = new LinkedHashMap<>();
            WsConnectionUpgradeRequest upgrade = (WsConnectionUpgradeRequest) event;
            for (Map.Entry<String, String> header : upgrade.getHttpRequest().getHeaders().entrySet()) {
                if (header.getKey().toLowerCase().startsWith("x-header-")) {
                    additionalHeaders.put(header.getKey(), header.getValue());
                }
            }
            additionalHeaders.put("a", "b");
            event.getConnection().accept(null, additionalHeaders);
        }
        return null;
    }

    @ApiRequest(pathElement = "acceptProtocol", protocol = WsProtocol.PROTOCOL_NAME)
    public ProtoResponse acceptProtocol(ProtoRequest request) throws IOException {
        WsEvent event = (WsEvent) request;
        if (event instanceof WsConnectionUpgradeRequest) {
            WsConnectionUpgradeRequest upgrade = (WsConnectionUpgradeRequest) request;
            Set<String> subprotocols = upgrade.getSubprotocols();
            event.getConnection().accept(
                    subprotocols.isEmpty() ? null : subprotocols.iterator().next(),
                    null);
        }
        return null;
    }

    @ApiRequest(pathElement = "acceptInvalidProtocol", protocol = WsProtocol.PROTOCOL_NAME)
    public ProtoResponse acceptInvalidProtocol(ProtoRequest request) throws IOException {
        WsEvent event = (WsEvent) request;
        if (event instanceof WsConnectionUpgradeRequest) {
            WsConnectionUpgradeRequest upgrade = (WsConnectionUpgradeRequest) request;
            event.getConnection().accept(UUID.randomUUID().toString(), Map.of("a", "b"));
        }
        return null;
    }

    @ApiRequest(pathElement = "authentication", protocol = WsProtocol.PROTOCOL_NAME)
    public ProtoResponse authentication(ProtoRequest request) throws IOException {
        WsEvent event = (WsEvent) request;
        if (event instanceof WsConnectionUpgradeRequest) {
            event.getConnection().accept();
        } else if (event instanceof WsConnectionOpened) {
            if (authorizationContext.isAuthenticated()) {
                event.getResponseWriter().writeResponse(
                        authorizationContext.getAuthorizedAccount().getPerson().getPersonName());
            } else {
                event.getResponseWriter().writeResponse("User is not authenticated!");
            }
        }
        return null;
    }

}
