
package startup.backend.kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import startup.backend.dto.NotificationEvent;

import java.net.InetSocketAddress;
import java.net.Socket;

@Component
@RequiredArgsConstructor
public class NotificationProducer {

    private final KafkaTemplate<String, NotificationEvent> kafkaTemplate;

    @Value("${app.notifications.enabled:false}")
    private boolean notificationsEnabled;


    @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
    private String bootstrapServers;


    private static final String TOPIC = "notification-topic-v2";

    public boolean isEnabled() {
        if (!notificationsEnabled) {
            return false;
        }

        String address = bootstrapServers.split(",")[0].trim();
        String[] parts = address.split(":");

        try (Socket socket = new Socket()) {
            socket.connect(
                    new InetSocketAddress(parts[0], Integer.parseInt(parts[1])),
                    1000
            );
            return true;
        } catch (Exception e) {
            System.out.println("Kafka is unavailable. Notifications skipped.");
            return false;
        }
    }

    public void sendNotification(NotificationEvent event) {

        // Kafka is not accessed when notifications are disabled
        if (!notificationsEnabled) {
            System.out.println(
                    "Notifications disabled. Skipping Kafka publishing."
            );
            return;
        }

        if (event == null) {
            System.err.println("Notification skipped: event is null");
            return;
        }

        try {
            kafkaTemplate.send(TOPIC, event)
                    .whenComplete((result, exception) -> {

                        if (exception != null) {
                            System.err.println(
                                    "Kafka notification failed: "
                                            + exception.getMessage()
                            );
                        } else {
                            System.out.println(
                                    "Notification published to topic: " + TOPIC
                            );
                        }
                    });

        } catch (Exception exception) {
            System.err.println(
                    "Kafka notification could not be sent: "
                            + exception.getMessage()
            );
        }
    }
}
