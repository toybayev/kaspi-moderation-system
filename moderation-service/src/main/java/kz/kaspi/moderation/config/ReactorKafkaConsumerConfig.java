package kz.kaspi.moderation.config;


import com.fasterxml.jackson.databind.ObjectMapper;
import kz.kaspi.moderation.event.AppealCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import reactor.kafka.receiver.ReceiverOptions;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Configuration
@RequiredArgsConstructor
public class ReactorKafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${app.kafka.topic.appeal-created}")
    private String appealCreatedTopic;

    @Value("${app.kafka.consumer-group}")
    private String consumerGroup;

    private final ObjectMapper objectMapper;




    @Bean
    public ReceiverOptions<String, AppealCreatedEvent> receiverOptions() {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, consumerGroup);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        JsonDeserializer<AppealCreatedEvent> valueDeserializer =
                new JsonDeserializer<>(AppealCreatedEvent.class, objectMapper);

        valueDeserializer.addTrustedPackages("*");
        valueDeserializer.setUseTypeHeaders(false);
        valueDeserializer.setRemoveTypeHeaders(true);

        return ReceiverOptions.<String, AppealCreatedEvent>create(props)
                .subscription(Collections.singleton(appealCreatedTopic))
                .withKeyDeserializer(new StringDeserializer())
                .withValueDeserializer(valueDeserializer);
    }


}
