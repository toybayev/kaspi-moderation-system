package kz.kaspi.appealproducer.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import kz.kaspi.appealproducer.event.AppealCreatedEvent;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaProducerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;


    @Bean
    public ObjectMapper kafkaObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        return mapper;
    }


    @Bean
    public ProducerFactory<String, AppealCreatedEvent> producerFactory(
            ObjectMapper kafkaObjectMapper) {

        Map<String, Object> configProps = new HashMap<>();
        configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);

        configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);


        configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);

        configProps.put(ProducerConfig.ACKS_CONFIG, "all");

        configProps.put(ProducerConfig.RETRIES_CONFIG, 3);

        configProps.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);

        configProps.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, "gzip");

        configProps.put(ProducerConfig.BATCH_SIZE_CONFIG, 16384);


        configProps.put(ProducerConfig.LINGER_MS_CONFIG, 10);

        JsonSerializer<AppealCreatedEvent> jsonSerializer =
                new JsonSerializer<>(kafkaObjectMapper);

        return new DefaultKafkaProducerFactory<>(
                configProps,
                new StringSerializer(),
                jsonSerializer
        );
    }


    @Bean
    public KafkaTemplate<String, AppealCreatedEvent> kafkaTemplate(
            ProducerFactory<String, AppealCreatedEvent> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }

}
