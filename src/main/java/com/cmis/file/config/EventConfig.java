package com.cmis.file.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EventConfig {

    public static final String DIRECT_EXCHANGE = "direct-exchange";

    public static final String MARK_SOCIETY_FILES_EVENT_QUEUE = "mark_society_files_event";
    public static final String ROUTING_KEY_MARK_SOCIETY_FILES_EVENT_QUEUE = "key_mark_society_files_event";

    public static final String ATTACHMENT_EVENT_QUEUE = "attachment_event_queue";
    public static final String ROUTING_KEY_ATTACHMENT_EVENT_QUEUE = "key_attachment_event";

    public static final String ATTACH_FILE_QUEUE = "attach_file_queue";
    public static final String ROUTING_KEY_ATTACH_FILE_QUEUE = "key_attach_file_queue";

    @Bean
    public DirectExchange directExchange() {
        return new DirectExchange(DIRECT_EXCHANGE);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(final ConnectionFactory connectionFactory) {
        final var rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(producerJackson2MessageConverter());
        return rabbitTemplate;
    }

    @Bean
    public Jackson2JsonMessageConverter producerJackson2MessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public Queue markSocietyFilesEventQueue() {
        return new Queue(MARK_SOCIETY_FILES_EVENT_QUEUE);
    }

    @Bean
    public Queue attachmentAlertQueue() {
        return new Queue(ATTACHMENT_EVENT_QUEUE);
    }

    @Bean
    public Queue attachFileQueue() {
        return new Queue(ATTACH_FILE_QUEUE);
    }

    @Bean
    public Binding markSocietyFilesEventBinding() {
        return BindingBuilder.bind(markSocietyFilesEventQueue()).to(directExchange()).with(ROUTING_KEY_MARK_SOCIETY_FILES_EVENT_QUEUE);
    }

    @Bean
    public Binding attachementAlertBinding() {
        return BindingBuilder.bind(attachmentAlertQueue()).to(directExchange()).with(ROUTING_KEY_ATTACHMENT_EVENT_QUEUE);
    }

    @Bean
    public Binding attachFileBinding() {
        return BindingBuilder.bind(attachFileQueue()).to(directExchange()).with(ROUTING_KEY_ATTACH_FILE_QUEUE);
    }
}
