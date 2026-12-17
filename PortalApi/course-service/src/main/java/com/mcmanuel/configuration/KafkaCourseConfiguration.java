package com.mcmanuel.configuration;

import lombok.RequiredArgsConstructor;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
@RequiredArgsConstructor
public class KafkaCourseConfiguration {

    @Bean
    public NewTopic notificationTopic(){
        return new NewTopic("notification-topic",5, (short) 1);
    }

    @Bean
    public NewTopic gradeTopic(){
        return new NewTopic("grade-topic",5, (short) 1);
    }

    @Bean
<<<<<<< HEAD
    public NewTopic staffAssignTopic(){
        return new NewTopic("staff-assign-topic",5, (short) 1);
    }


    @Bean
=======
>>>>>>> b7bc713b220e64ff7364ce93602269a728dc7eeb
    public Map<String,Object> producerConfig(){
        Map<String,Object> props =new HashMap<>();

        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JacksonJsonSerializer.class);
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");

        return props;
    }

    @Bean
    public ProducerFactory<String,Object> producerFactory(){
        return new DefaultKafkaProducerFactory<>(producerConfig());
    }

    @Bean
    public KafkaTemplate<String,Object> kafkaTemplate(){
        return new KafkaTemplate<>(producerFactory());
    }

}
