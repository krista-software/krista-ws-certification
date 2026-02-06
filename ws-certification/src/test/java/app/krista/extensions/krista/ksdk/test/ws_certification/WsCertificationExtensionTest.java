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

package app.krista.extensions.krista.ksdk.test.ws_certification;

import app.krista.extension.request.protos.ws.WsUpgradeHeaderNames;
import com.kristasoft.common.io.UTF8ReaderInputStream;
import com.kristasoft.common.io.Unicodes;
import jakarta.websocket.*;
import org.junit.*;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.io.Reader;
import java.net.URI;
import java.nio.ByteBuffer;
import java.util.*;

@Ignore("Requires proper configuration and running appliance!")
@SuppressWarnings({"unused", "try"})
public class WsCertificationExtensionTest {

    public static final String ROUTING_ID = "TYVolHECXEONc8POFMvyGQ_e_e";

    public static final String HOST = "localhost:8765";
    public static final String WS_URI = "ws://" + HOST + "/extension/api/";
    public static final String HTTP_URI = "http://" + HOST + "/extension/api/";

    public static final String ACCOUNT_NAME = "tarun";

    public static List<Object> result = new ArrayList<>();

    @ClientEndpoint
    public static class MessageHandler {

        @OnOpen
        public void onOpen() {
            result.add("On Open!");
        }

        @OnClose
        public void onClose(CloseReason reason) {
            result.add(reason);
        }

        @OnMessage
        public void handleTextFrame(Session session, String in) {
            result.add(in);
        }

        @OnMessage
        public void handleBinFrame(byte[] in) {
            result.add(in);
        }

        @OnMessage
        public void onPong(PongMessage pongMessage) {
            result.add(pongMessage);
        }

        @OnError
        public void handleError(Throwable cause) {
            result.add(cause.getMessage());
        }

    }

    private URI getWsUri(String endpoint) {
        return URI.create(WS_URI + ROUTING_ID + endpoint);
    }

    private Invocation.Builder getHttpUpgradeRequest(String endpoint) {
        return getHttpUpgradeRequest(ROUTING_ID, endpoint);
    }

    private Invocation.Builder getHttpUpgradeRequest(String routingId, String endpoint) {
        return ClientBuilder.newClient()
                .target(HTTP_URI + routingId + endpoint)
                .request()
                .header(WsUpgradeHeaderNames.CONNECTION, "Upgrade")
                .header(WsUpgradeHeaderNames.HOST, HOST)
                .header(WsUpgradeHeaderNames.ORIGIN, "http://" + HOST)
                .header(WsUpgradeHeaderNames.SEC_WEBSOCKET_KEY, "ahcqla4Fby0opSSwCBwtjA==")
                .header(WsUpgradeHeaderNames.SEC_WEBSOCKET_VERSION, 13)
                .header(WsUpgradeHeaderNames.UPGRADE, "websocket");
    }

    private String readFromEvent(Object event) throws IOException {
        if (event instanceof Reader) {
            return Unicodes.fromUTF8(new UTF8ReaderInputStream((Reader) event));
        }
        if (event instanceof byte[]) {
            return new String((byte[]) event);
        }
        if (event instanceof String) {
            return (String) event;
        }
        if (event instanceof char[]) {
            return new String((char[]) event);
        }
        return null;
    }

    @BeforeClass
    public static void allowRestrictedHeaders() {
        System.setProperty("sun.net.http.allowRestrictedHeaders", "true");
    }

    @Before
    public void resetResult() throws InterruptedException {
        Thread.sleep(5_000); // give time for others to complete
        result.clear();
    }

    @Test()
    public void testText_N_frames() throws IOException, DeploymentException, InterruptedException {
        // Given
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        URI uri = getWsUri("/echo");
        int N = 1_000;
        Set<String> messages = new HashSet<>();
        try (Session session = container.connectToServer(MessageHandler.class, uri)) {

            // When
            Thread.sleep(100);
            for (int i = 1; i <= N; i++) {
                String s = "message_" + i;
                session.getBasicRemote().sendText(s);
                messages.add(s);
                Thread.sleep(50);
            }
        }
        // Then
        Thread.sleep(20_000);
        Assert.assertEquals(N + 2, result.size());
        Assert.assertEquals("On Open!", result.get(0));
        Set<String> newMessages = new HashSet<>();
        for (Object message : result) {
            if (message instanceof String && ((String) message).contains("message")) {
                newMessages.add((String) message);
            }
        }
        Assert.assertEquals(messages, newMessages);
        Assert.assertEquals(CloseReason.CloseCodes.NORMAL_CLOSURE, ((CloseReason) result.get(N + 1)).getCloseCode());
    }

    @Test
    public void testLargeTextFrame() throws IOException, DeploymentException, InterruptedException {
        // Given
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        URI uri = getWsUri("/echo");
        int SIZE = 65536;
        String maxMessage = new String(new char[SIZE]); // 64k bytes
        try (Session session = container.connectToServer(MessageHandler.class, uri)) {
            session.setMaxTextMessageBufferSize(SIZE);
            session.getBasicRemote().sendText(maxMessage);
            Thread.sleep(1_000);
        }

        // Then
        Assert.assertEquals("On Open!", result.get(0));
        Assert.assertEquals(maxMessage, result.get(1));
        Assert.assertEquals(CloseReason.CloseCodes.NORMAL_CLOSURE, ((CloseReason) result.get(2)).getCloseCode());
    }

    @Test
    public void testLargeTextFrameFailure() throws IOException, DeploymentException, InterruptedException {
        // Given
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        URI uri = getWsUri("/echo");
        int SIZE = 65536;
        String maxMessage = new String(new char[SIZE + 1]); // 64k+1 bytes
        try (Session session = container.connectToServer(MessageHandler.class, uri)) {
            session.getBasicRemote().sendText(maxMessage);
            Thread.sleep(1_000);
        }

        // Then
        Assert.assertEquals("On Open!", result.get(0));
        Assert.assertEquals(CloseReason.CloseCodes.TOO_BIG, ((CloseReason) result.get(1)).getCloseCode());
    }

    @Test
    public void testContinuationText() throws IOException, DeploymentException, InterruptedException {
        // Given
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        URI uri = getWsUri("/echo");
        int SIZE = 1024;
        char[] s = new char[SIZE];
        char[] c = new char[SIZE];
        char[] e = new char[SIZE];
        Arrays.fill(s, 's');
        Arrays.fill(c, 'c');
        Arrays.fill(e, 'e');
        String start = new String(s);
        String continuation = new String(c);
        String end = new String(e);// 64k bytes
        int n = 10;

        try (Session session = container.connectToServer(MessageHandler.class, uri)) {
            session.getBasicRemote().sendText(start, false);
            Thread.sleep(300);
            for (int i = 0; i < n; i++) {
                session.getBasicRemote().sendText(continuation, false);
                Thread.sleep(300);
            }
            session.getBasicRemote().sendText(end, true);
            Thread.sleep(300);
        }

        // Then
        Assert.assertEquals("On Open!", result.get(0));
        Assert.assertEquals(start + continuation.repeat(n) + end, result.get(1));
        Assert.assertEquals(CloseReason.CloseCodes.NORMAL_CLOSURE, ((CloseReason) result.get(2)).getCloseCode());
    }

    @Test
    public void testLargeFrameContinuationText() throws IOException, DeploymentException, InterruptedException {
        // Given
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        URI uri = getWsUri("/echo");
        int SIZE = 65336;
        char[] s = new char[SIZE];
        char[] c = new char[SIZE];
        char[] e = new char[SIZE - 1];
        Arrays.fill(s, 's');
        Arrays.fill(c, 'c');
        Arrays.fill(e, 'e');
        String start = new String(s);
        String continuation = new String(c);
        String end = new String(e);// 64k bytes
        int n = 10;

        try (Session session = container.connectToServer(MessageHandler.class, uri)) {
            session.getBasicRemote().sendText(start, false);
            Thread.sleep(3000);
            for (int i = 0; i < n; i++) {
                session.getBasicRemote().sendText(continuation, false);
                Thread.sleep(3000);
            }
            session.getBasicRemote().sendText(end, true);
            Thread.sleep(3000);
        }

        // Then
        Assert.assertEquals("On Open!", result.get(0));
        Assert.assertEquals(start + continuation.repeat(n) + end, result.get(1));
        Assert.assertEquals(CloseReason.CloseCodes.NORMAL_CLOSURE, ((CloseReason) result.get(2)).getCloseCode());
    }

    @Test(timeout = 5_000)
    public void testBinFrame() throws IOException, DeploymentException, InterruptedException {
        // Given
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        URI uri = getWsUri("/echo");
        try (Session session = container.connectToServer(MessageHandler.class, uri)) {

            // When
            Thread.sleep(100);
            session.getBasicRemote().sendBinary(ByteBuffer.wrap(new byte[]{0, 1, 2, 3, 4}));
            Thread.sleep(100);
        }

        // Then
        Assert.assertEquals(3, result.size());
        Assert.assertEquals("On Open!", result.get(0));
        Assert.assertArrayEquals(new byte[]{0, 1, 2, 3, 4}, ((byte[]) result.get(1)));
        Assert.assertEquals(CloseReason.CloseCodes.NORMAL_CLOSURE, ((CloseReason) result.get(2)).getCloseCode());
    }

    @Test(timeout = 5_000)
    public void testLargeBinFrame() throws IOException, DeploymentException, InterruptedException {
        // Given
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        URI uri = getWsUri("/echo");
        int SIZE = 65_536;
        byte[] bytes = new byte[SIZE];
        for (int i = 0; i < SIZE; i++) {
            bytes[i] = (byte) i;
        }
        try (Session session = container.connectToServer(MessageHandler.class, uri)) {
            // When
            Thread.sleep(100);
            session.getBasicRemote().sendBinary(ByteBuffer.wrap(bytes));
            Thread.sleep(100);
        }

        // Then
        Assert.assertEquals(3, result.size());
        Assert.assertEquals("On Open!", result.get(0));
        Assert.assertArrayEquals(bytes, ((byte[]) result.get(1)));
        Assert.assertEquals(CloseReason.CloseCodes.NORMAL_CLOSURE, ((CloseReason) result.get(2)).getCloseCode());
    }

    @Test
    public void testContinousBinFrame() throws IOException, DeploymentException, InterruptedException {
        // Given
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        URI uri = getWsUri("/echo");
        int SIZE = 65_535;
        try (Session session = container.connectToServer(MessageHandler.class, uri)) {
            // When
            new Thread(() -> {
                try {
                    byte[] buffer = new byte[SIZE];
                    for (int i = 0; i < buffer.length; i++) {
                        buffer[i] = (byte) ('a' + (i % 26));
                    }
                    System.out.println("Buffer created!");
                    for (int i = 0; i < 10 && session.isOpen(); i++) {
                        System.out.println("Sending: " + i);
                        session.getBasicRemote().sendBinary(ByteBuffer.wrap(buffer), false);
                    }
                    if (session.isOpen()) {
                        System.out.println("Sending: last");
                        session.getBasicRemote().sendBinary(ByteBuffer.wrap(buffer), true);
                    }
                } catch (IOException cause) {
                    System.err.println(cause.getMessage());
                }
            }).start();
            Thread.sleep(18_000);
        }
        Assert.assertEquals("On Open!", result.get(0));
        byte[] in = (byte[]) result.get(1);
        int nbytes = 0;
        for (int read : in) {
            Assert.assertEquals((byte) ('a' + ((nbytes % SIZE) % 26)), read);
            nbytes++;
        }
        Assert.assertEquals(SIZE * 11, nbytes);
        Assert.assertEquals(CloseReason.CloseCodes.NORMAL_CLOSURE, ((CloseReason) result.get(2)).getCloseCode());
    }

    @Test
    public void testLargeContinousBinFrame() throws IOException, DeploymentException, InterruptedException {
        // Given
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        URI uri = getWsUri("/echo");
        int SIZE = 65_536;
        try (Session session = container.connectToServer(MessageHandler.class, uri)) {

            // When
            new Thread(() -> {
                try {
                    byte[] buffer = new byte[SIZE];
                    for (int i = 0; i < buffer.length; i++) {
                        buffer[i] = (byte) ('a' + (i % 26));
                    }
                    System.out.println("Buffer created!");
                    for (int i = 0; i < 10 && session.isOpen(); i++) {
                        System.out.println("Sending: " + i);
                        session.getBasicRemote().sendBinary(ByteBuffer.wrap(buffer), false);
                    }
                    if (session.isOpen()) {
                        System.out.println("Sending: last");
                        session.getBasicRemote().sendBinary(ByteBuffer.wrap(buffer), true);
                    }
                } catch (IOException cause) {
                    System.err.println(cause.getMessage());
                }
            }).start();
            Thread.sleep(18_000);
        }
        Assert.assertEquals("On Open!", result.get(0));
        byte[] in = (byte[]) result.get(1);
        int nbytes = 0;
        for (int read : in) {
            Assert.assertEquals((byte) ('a' + ((nbytes % SIZE) % 26)), read);
            nbytes++;
        }
        Assert.assertEquals(SIZE * 11, nbytes);
        Assert.assertEquals(CloseReason.CloseCodes.NORMAL_CLOSURE, ((CloseReason) result.get(2)).getCloseCode());
    }

    @Test(timeout = 5_000)
    public void testClientPingPongAuto() throws IOException, DeploymentException, InterruptedException {
        // Given
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        URI uri = getWsUri("/clientPingPongAuto");
        try (Session session = container.connectToServer(MessageHandler.class, uri)) {

            // When
            Thread.sleep(100);
            session.getBasicRemote().sendPing(ByteBuffer.wrap(new byte[]{0, 1, 2, 3, 4}));
            Thread.sleep(100);
        }

        // Then
        Assert.assertEquals(3, result.size());
        Assert.assertEquals("On Open!", result.get(0));
        Assert.assertArrayEquals(new byte[]{0, 1, 2, 3, 4}, ((PongMessage) result.get(1)).getApplicationData().array());
        Assert.assertEquals(CloseReason.CloseCodes.NORMAL_CLOSURE, ((CloseReason) result.get(2)).getCloseCode());
    }

    @Test(timeout = 5_000)
    public void testClientPingPongManual() throws IOException, DeploymentException, InterruptedException {
        // Given
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        URI uri = getWsUri("/clientPingPongManual");
        try (Session session = container.connectToServer(MessageHandler.class, uri)) {

            // When
            Thread.sleep(100);
            session.getBasicRemote().sendPing(ByteBuffer.wrap(new byte[]{0, 1, 2, 3, 4}));
            Thread.sleep(100);
        }

        // Then
        Assert.assertEquals(4, result.size());
        Assert.assertEquals("On Open!", result.get(0));
        Assert.assertArrayEquals(new byte[]{0, 1, 2, 3, 4}, ((PongMessage) result.get(1)).getApplicationData().array());
        Assert.assertArrayEquals(new byte[]{0, 1, 2, 3, 4}, (byte[]) result.get(2));
        Assert.assertEquals(CloseReason.CloseCodes.NORMAL_CLOSURE, ((CloseReason) result.get(3)).getCloseCode());
    }

    @Test(timeout = 5_000)
    public void testServerPingPongManual() throws IOException, DeploymentException, InterruptedException {
        // Given
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        URI uri = getWsUri("/serverPingPongManual");
        try (Session session = container.connectToServer(MessageHandler.class, uri)) {

            // When
            Thread.sleep(2_000);
        }

        // Then
        Assert.assertEquals(3, result.size());
        Assert.assertEquals("On Open!", result.get(0));
        Assert.assertEquals("manual ping!", new String((byte[]) result.get(1)));
        Assert.assertEquals(CloseReason.CloseCodes.NORMAL_CLOSURE, ((CloseReason) result.get(2)).getCloseCode());
    }

    @Test(timeout = 5_000)
    public void testClientCloseWithoutReason() throws IOException, DeploymentException, InterruptedException {
        //Given
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        URI uri = getWsUri("/clientCloseWithoutReason");
        try (Session session = container.connectToServer(MessageHandler.class, uri)) {

            //When
            Thread.sleep(100);
            session.close(new CloseReason(() -> 4444, null));
            Thread.sleep(100);

            //Then
            Assert.assertEquals(2, result.size());
            Assert.assertEquals("On Open!", result.get(0));
            CloseReason closeReason = (CloseReason) result.get(1);
            Assert.assertEquals(4444, closeReason.getCloseCode().getCode());
            Assert.assertEquals("", closeReason.getReasonPhrase());
        }

    }

    @Test(timeout = 5_000)
    public void testClientCloseWithReason() throws IOException, DeploymentException, InterruptedException {
        //Given
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        URI uri = getWsUri("/clientCloseWithReason");
        try (Session session = container.connectToServer(MessageHandler.class, uri)) {

            //When
            Thread.sleep(100);
            session.close(new CloseReason(() -> 4444, "client close test"));
            Thread.sleep(100);

            //Then
            Assert.assertEquals(2, result.size());
            Assert.assertEquals("On Open!", result.get(0));
            CloseReason closeReason = (CloseReason) result.get(1);
            Assert.assertEquals(4444, closeReason.getCloseCode().getCode());
            Assert.assertEquals("client close test", closeReason.getReasonPhrase());
        }
    }

    @Test(timeout = 5_000)
    public void testServerCloseWithoutReason() throws IOException, DeploymentException, InterruptedException {
        //Given
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        URI uri = getWsUri("/serverCloseWithoutReason");
        try (Session session = container.connectToServer(MessageHandler.class, uri)) {

            //When
            Thread.sleep(100);

            //Then
            Assert.assertEquals(2, result.size());
            Assert.assertEquals("On Open!", result.get(0));
            CloseReason closeReason = (CloseReason) result.get(1);
            Assert.assertEquals(4444, closeReason.getCloseCode().getCode());
            Assert.assertEquals("Close status #4444", closeReason.getReasonPhrase());
        }
    }

    @Test(timeout = 5_000)
    public void testServerCloseWithReason() throws IOException, DeploymentException, InterruptedException {
        //Given
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        URI uri = getWsUri("/serverCloseWithReason");
        try (Session session = container.connectToServer(MessageHandler.class, uri)) {

            //When
            Thread.sleep(100);

            //Then
            Assert.assertEquals(2, result.size());
            Assert.assertEquals("On Open!", result.get(0));
            CloseReason closeReason = (CloseReason) result.get(1);
            Assert.assertEquals(4444, closeReason.getCloseCode().getCode());
            Assert.assertEquals("Server Close Reason", closeReason.getReasonPhrase());
        }
    }

    @Test(timeout = 5_000)
    public void testOpenIncorrectRoutingId() {
        // Given
        Invocation.Builder httpUpgradeRequest = getHttpUpgradeRequest("nonExistingRoutingId", "/someRequestId");

        // When
        Response result = httpUpgradeRequest.get();

        // Then
        Assert.assertEquals(404, result.getStatusInfo().getStatusCode());
        Assert.assertEquals(
                "No request defined in extension for URI: /extension/api/nonExistingRoutingId/someRequestId",
                result.readEntity(String.class));
    }

    @Test(timeout = 5_000)
    public void testOpenNoRequestId() {
        // Given
        Invocation.Builder httpUpgradeRequest = getHttpUpgradeRequest("");

        // When
        Response result = httpUpgradeRequest.get();

        // Then
        Assert.assertEquals(400, result.getStatusInfo().getStatusCode());
        Assert.assertEquals("Invalid URL /extension/api/" + ROUTING_ID + ": No request id found!",
                result.readEntity(String.class));
    }

    @Test(timeout = 5_000)
    public void testOpenEmptyRequestId() {
        // Given
        Invocation.Builder httpUpgradeRequest = getHttpUpgradeRequest("/");

        // When
        Response result = httpUpgradeRequest.get();

        // Then
        Assert.assertEquals(400, result.getStatusInfo().getStatusCode());
        Assert.assertEquals("Invalid URL /extension/api/" + ROUTING_ID + "/: No request id found!",
                result.readEntity(String.class));
    }

    @Test(timeout = 5_000)
    public void testOpenIncorrectRequestId() {
        // Given
        Invocation.Builder httpUpgradeRequest = getHttpUpgradeRequest("/nonExistingRequestId");

        // When
        Response result = httpUpgradeRequest.get();

        // Then
        Assert.assertEquals(404, result.getStatusInfo().getStatusCode());
        Assert.assertEquals(
                "No request defined in extension for URI: "+"/nonExistingRequestId",
                result.readEntity(String.class));
    }

    @Test(timeout = 5_000)
    public void testOpenWithoutPath() throws IOException, DeploymentException, InterruptedException {
        // Given
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        URI uri = getWsUri("/openWithExtraSubPath");
        try (Session session = container.connectToServer(MessageHandler.class, uri)) {

            // When
            Thread.sleep(100);
        }

        // Then
        Assert.assertEquals(3, result.size());
        Assert.assertEquals("On Open!", result.get(0));
        Assert.assertEquals("/openWithExtraSubPath", readFromEvent(result.get(1)));
        Assert.assertEquals(CloseReason.CloseCodes.NORMAL_CLOSURE, ((CloseReason) result.get(2)).getCloseCode());
    }

    @Test(timeout = 5_000)
    public void testOpenWithRootPath() throws IOException, DeploymentException, InterruptedException {
        // Given
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        URI uri = getWsUri("/openWithExtraSubPath/");
        try (Session session = container.connectToServer(MessageHandler.class, uri)) {

            // When
            Thread.sleep(100);
        }

        // Then
        Assert.assertEquals(3, result.size());
        Assert.assertEquals("On Open!", result.get(0));
        Assert.assertEquals("/openWithExtraSubPath/", readFromEvent(result.get(1)));
        Assert.assertEquals(CloseReason.CloseCodes.NORMAL_CLOSURE, ((CloseReason) result.get(2)).getCloseCode());
    }

    @Test
    public void testOpenWithExtraSubPath() throws IOException, DeploymentException, InterruptedException {
        // Given
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        URI uri = getWsUri("/openWithExtraSubPath/dummy?abc=def");
        try (Session session = container.connectToServer(MessageHandler.class, uri)) {

            // When
            Thread.sleep(100);
        }

        // Then
        Assert.assertEquals(3, result.size());
        Assert.assertEquals("On Open!", result.get(0));
        Assert.assertEquals("/openWithExtraSubPath/dummy?abc=def", readFromEvent(result.get(1)));
        Assert.assertEquals(CloseReason.CloseCodes.NORMAL_CLOSURE, ((CloseReason) result.get(2)).getCloseCode());
    }

    @Test
    public void testRejectWithInvalidProtocol() {
        // Given
        Invocation.Builder httpUpgradeRequest = getHttpUpgradeRequest("/acceptInvalidProtocol");
        httpUpgradeRequest.header(WsUpgradeHeaderNames.SEC_WEBSOCKET_PROTOCOL, "abc, def");

        // When
        Response result = httpUpgradeRequest.get();

        // Then
        Assert.assertEquals(500, result.getStatusInfo().getStatusCode());
        Assert.assertTrue(result.readEntity(String.class).startsWith("Not requested subprotocol: "));
    }

    @Test(timeout = 5_000)
    public void testAcceptWithValidProtocol() {
        // Given
        Invocation.Builder httpUpgradeRequest = getHttpUpgradeRequest("/acceptProtocol");
        httpUpgradeRequest.header(WsUpgradeHeaderNames.SEC_WEBSOCKET_PROTOCOL, "abc, def");

        // When
        Response result = httpUpgradeRequest.get();

        // Then
        Assert.assertEquals(101, result.getStatusInfo().getStatusCode());
        Assert.assertEquals("abc", result.getHeaderString(WsUpgradeHeaderNames.SEC_WEBSOCKET_PROTOCOL));
    }

    @Test(timeout = 5_000)
    public void testRejectWithHttp() {
        // Given
        Invocation.Builder httpUpgradeRequest = getHttpUpgradeRequest("/rejectWithHttp");

        // When
        Response result = httpUpgradeRequest.get();

        // Then
        Assert.assertEquals(444, result.getStatusInfo().getStatusCode());
        Assert.assertEquals("Secret!", result.readEntity(String.class));
    }

    @Test(timeout = 5_000)
    public void testWithAdditionalHeaders() {
        // Given
        Invocation.Builder httpUpgradeRequest = getHttpUpgradeRequest("/acceptWithHeaders")
                .header("X-Header-Foo", "bar")
                .header("X-Header-Abc", "DEF");

        // When
        Response result = httpUpgradeRequest.get();

        // Then
        Assert.assertEquals(101, result.getStatusInfo().getStatusCode());
        Assert.assertEquals("bar", result.getHeaders().getFirst("X-Header-Foo"));
        Assert.assertEquals("DEF", result.getHeaders().getFirst("X-Header-Abc"));
        Assert.assertEquals("b", result.getHeaders().getFirst("a"));
    }

    @Test(timeout = 5_000)
    public void testAuthentication() throws IOException, DeploymentException, InterruptedException {
        //Given
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        URI uri = getWsUri("/authentication");
        try (Session session = container.connectToServer(MessageHandler.class, uri)) {

            //When
            Thread.sleep(100);
        }

        //Then
        Assert.assertEquals(3, result.size());
        Assert.assertEquals("On Open!", result.get(0));
        Assert.assertEquals(ACCOUNT_NAME, readFromEvent(result.get(1)));
        Assert.assertEquals(CloseReason.CloseCodes.NORMAL_CLOSURE, ((CloseReason) result.get(2)).getCloseCode());
    }

}
