package startup.backend.meetinglanding.test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CountDownLatch;

public class MeetingPeopleWebSocketTestClient {

    private static final String MEETING_ID = "2736896f-480f-4fab-bc29-a99aaa7284c5";
    private static final String WEBSOCKET_URL = "ws://localhost:8083/ws";

    public static void main(String[] args) throws Exception {
        CountDownLatch keepAlive = new CountDownLatch(1);
        HttpClient client = HttpClient.newHttpClient();
        WebSocket.Listener listener = new WebSocket.Listener() {
            private boolean connected = false;

            @Override
            public void onOpen(WebSocket webSocket) {
                System.out.println("=================================");
                System.out.println("WebSocket connected!");
                System.out.println("=================================");
                String connectFrame =
                        "CONNECT\n" +
                                "accept-version:1.2\n" +
                                "host:localhost\n" +
                                "Authorization:Bearer " + "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJzaHJleV85NkBnbWFpbGNvbSIsInVzZXJJZCI6Miwicm9sZXMiOlsiUk9MRV9VU0VSIl0sImlhdCI6MTc4ODQ1OTMzNSwiZXhwIjoxNzg4NDYyOTM1fQ.dEYzVaGN6LPSTdH6cRTLEAYuHWkW1jY0TOem5YR40wc" + "\n" +
                                "\n" +
                                "\0";
                webSocket.sendText(connectFrame, true);
                System.out.println("STOMP CONNECT sent.");
                WebSocket.Listener.super.onOpen(webSocket);
            }

            @Override
            public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
                String message = data.toString();
                System.out.println();
                System.out.println("---------- SERVER MESSAGE ----------");
                System.out.println(message);
                System.out.println("------------------------------------");

//                if (message.startsWith("CONNECTED")) {
//                    connected = true;
//                    String subscribeFrame =
//                            "SUBSCRIBE\n" +
//                                    "id:people-1\n" +
//                                    "destination:/topic/meeting/"
//                                    + MEETING_ID
//                                    + "/people\n" +
//                                    "\n" +
//                                    "\0";
//
//                    webSocket.sendText(subscribeFrame, true);
//                    System.out.println();
//                    System.out.println("Subscribed to:");
//                    System.out.println(
//                            "/topic/meeting/"
//                                    + MEETING_ID
//                                    + "/people"
//                    );
//                }
                if (message.startsWith("CONNECTED")) {
                    connected = true;

                    // Subscribe to People updates
                    String peopleSubscribeFrame =
                            "SUBSCRIBE\n" +
                                    "id:people-1\n" +
                                    "destination:/topic/meeting/"
                                    + MEETING_ID
                                    + "/people\n" +
                                    "\n" +
                                    "\0";

                    webSocket.sendText(peopleSubscribeFrame, true);

                    System.out.println();
                    System.out.println("Subscribed to:");
                    System.out.println(
                            "/topic/meeting/"
                                    + MEETING_ID
                                    + "/people"
                    );


                    // Subscribe to Chat updates
                    String chatSubscribeFrame =
                            "SUBSCRIBE\n" +
                                    "id:chat-1\n" +
                                    "destination:/topic/meeting/"
                                    + MEETING_ID
                                    + "/chat\n" +
                                    "\n" +
                                    "\0";

                    webSocket.sendText(chatSubscribeFrame, true);

                    System.out.println();
                    System.out.println("Subscribed to:");
                    System.out.println(
                            "/topic/meeting/"
                                    + MEETING_ID
                                    + "/chat"
                    );
                }
                WebSocket.Listener.super.onText(webSocket, data, last);
                return null;
            }

            @Override
            public void onError(WebSocket webSocket, Throwable error) {
                System.out.println();
                System.out.println("========== WEBSOCKET ERROR ==========");
                error.printStackTrace();
                System.out.println("=====================================");
            }

            @Override
            public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
                System.out.println();
                System.out.println("=================================");
                System.out.println("WebSocket closed");
                System.out.println("Status: " + statusCode);
                System.out.println("Reason: " + reason);
                System.out.println("=================================");
                keepAlive.countDown();
                return WebSocket.Listener.super.onClose(webSocket, statusCode, reason);
            }
        };

        client.newWebSocketBuilder().buildAsync(URI.create(WEBSOCKET_URL), listener);
        System.out.println();
        System.out.println("Waiting for WebSocket messages...");
        System.out.println("Press Ctrl+C to stop.");
        keepAlive.await();
    }
}