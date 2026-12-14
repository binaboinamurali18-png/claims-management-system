package com.assessment.claims.service;

import com.assessment.claims.domain.Claim;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class ClaimEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(ClaimEventPublisher.class);
    private final KafkaTemplate<String, String> kafkaTemplate;
    @Value("${app.kafka.enabled:false}") private boolean kafkaEnabled;
    @Value("${app.kafka.topic:claims.events}") private String topic;

    public ClaimEventPublisher(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(Claim claim, String eventType) {
        String payload = "{\"eventType\":\"" + eventType + "\",\"claimId\":\"" +
                claim.getId() + "\",\"status\":\"" + claim.getStatus() + "\"}";
        if (kafkaEnabled) {
            kafkaTemplate.send(topic, claim.getId(), payload)
                .whenComplete((result, error) -> {
                    if (error != null) log.error("Could not publish claim event {}", payload, error);
                    else log.info("Published claim event to Kafka: {}", payload);
                });
        } else {
            log.info("Kafka disabled; event recorded locally: {}", payload);
        }
    }
}
