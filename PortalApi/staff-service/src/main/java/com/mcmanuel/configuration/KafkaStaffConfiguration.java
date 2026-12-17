package com.mcmanuel.configuration;

import com.mcmanuel.pojo.LecturerCourseUpdate;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaStaffConfiguration {

    @Bean
    public ConsumerFactory<String,Object> consumerConfig(){
        Map<String,Object> prop = new HashMap<>();

        prop.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        prop.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JacksonJsonDeserializer.class);
        prop.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        prop.put(JacksonJsonDeserializer.TRUSTED_PACKAGES,"xom.mcmanuel.pojo");
        prop.put(JacksonJsonDeserializer.USE_TYPE_INFO_HEADERS,false);
        prop.put(JacksonJsonDeserializer.VALUE_DEFAULT_TYPE, LecturerCourseUpdate.class);

        return new DefaultKafkaConsumerFactory<>(prop);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String,Object> containerFactory(){
        ConcurrentKafkaListenerContainerFactory<String,Object> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerConfig());
        return factory;
    }
}
