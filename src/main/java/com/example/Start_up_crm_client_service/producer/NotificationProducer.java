//package com.example.Start_up_crm_client_service.producer;
//
//import com.example.Start_up_crm_client_service.dto.NotificationEvent;
//import lombok.RequiredArgsConstructor;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.kafka.core.KafkaTemplate;
//import org.springframework.stereotype.Service;
//
//@Service
//@RequiredArgsConstructor
//public class NotificationProducer {
//
//    private final KafkaTemplate<String, NotificationEvent> kafkaTemplate;
//
//    @Value("${notification.kafka.topic}")
//    private String topic;
//
//    public void send(NotificationEvent event) {
//        kafkaTemplate.send(topic, event);
//    }
//}