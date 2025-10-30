package com.cmis.file.events;

import com.cmis.file.config.EventConfig;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class EventConfigTest {

    @Autowired
    private DirectExchange directExchange;

    @Autowired
    private Queue auditQueue;

    @Autowired
    private Queue nameReservedApprovalQueue;

    @Autowired
    private Queue nameApprovalResponseQueue;

    @Autowired
    private Binding reportBinding;

    @Autowired
    private Binding nameReservedApprovalBinding;

    private Binding nameApprovalResponseBinding;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Test
    void testExchangeExists() {
        assertThat(directExchange).isNotNull();
        assertThat(directExchange.getName()).isEqualTo(EventConfig.DIRECT_EXCHANGE);
    }
}
