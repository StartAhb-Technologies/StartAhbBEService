package com.startahb.crm.leave.kafka;


import com.startahb.crm.leave.dto.request.NotificationEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationProducer {

    private final KafkaTemplate<String, NotificationEvent> kafkaTemplate;

    @Value("${notification.kafka.topic:notification-topic}")
    private String topic;

    public void sendNotification(NotificationEvent event) {
        try {
            System.out.println("Publishing leave notification event to Kafka topic: " + topic);
            kafkaTemplate.send(topic, event);
        } catch (Exception e) {
            System.err.println("Failed to send leave notification event to Kafka: " + e.getMessage());
        }
    }
}