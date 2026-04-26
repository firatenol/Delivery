package com.example.orderservice.kafka;

import java.util.HashMap;
import java.util.Map;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.LongDeserializer;
import org.apache.kafka.common.serialization.LongSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.*;
import com.example.common.http.kafka.DeliveryAssignedEvent;
import com.example.common.http.kafka.OrderPaidEvent;

@Configuration
@EnableKafka
public class KafkaConfig {

    // ============ Producer для OrderPaidEvent ============
    
    @Bean
    public ProducerFactory<Long, OrderPaidEvent> orderPaidEventProducerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, LongSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, 
                org.springframework.kafka.support.serializer.JsonSerializer.class);
        return new DefaultKafkaProducerFactory<>(props);
    }

    @Bean
    public KafkaTemplate<Long, OrderPaidEvent> orderPaidKafkaTemplate(
            ProducerFactory<Long, OrderPaidEvent> orderPaidEventProducerFactory) {
        return new KafkaTemplate<>(orderPaidEventProducerFactory);
    }

    // ============ Consumer для DeliveryAssignedEvent ============
    
    @Bean
    public ConsumerFactory<Long, DeliveryAssignedEvent> deliveryAssignedEventConsumerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "order-service-group");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, LongDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, 
                org.springframework.kafka.support.serializer.JsonDeserializer.class);
        props.put(org.springframework.kafka.support.serializer.JsonDeserializer.TRUSTED_PACKAGES, 
                "com.example.common.http.kafka");
        return new DefaultKafkaConsumerFactory<>(props);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<Long, DeliveryAssignedEvent> 
            deliveryAssignedEventListenerFactory(
                    ConsumerFactory<Long, DeliveryAssignedEvent> deliveryAssignedEventConsumerFactory) {
        ConcurrentKafkaListenerContainerFactory<Long, DeliveryAssignedEvent> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(deliveryAssignedEventConsumerFactory);
        factory.setBatchListener(false);
        return factory;
    }
}