package com.pedidos360.notification.config;

import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String DIRECT_EXCHANGE = "pedidos.direct";
    public static final String TOPIC_EXCHANGE = "pedidos.topic";
    public static final String DEAD_LETTER_EXCHANGE = "pedidos.dlx";

    public static final String NOTIFICACION_QUEUE = "pedidos.notificacion";
    public static final String INVENTARIO_QUEUE = "pedidos.inventario";
    public static final String AUDITORIA_QUEUE = "pedidos.auditoria.rabbit";

    public static final String NOTIFICACION_DLQ = "pedidos.notificacion.dlq";
    public static final String INVENTARIO_DLQ = "pedidos.inventario.dlq";
    public static final String AUDITORIA_DLQ = "pedidos.auditoria.rabbit.dlq";

    public static final String PEDIDO_CREADO_KEY = "pedido.creado";

    @Bean
    public Declarables pedidosRabbitTopology() {
        DirectExchange direct = new DirectExchange(DIRECT_EXCHANGE, true, false);
        TopicExchange topic = new TopicExchange(TOPIC_EXCHANGE, true, false);
        DirectExchange dlx = new DirectExchange(DEAD_LETTER_EXCHANGE, true, false);

        Queue notificacion = colaConDlq(NOTIFICACION_QUEUE, NOTIFICACION_DLQ);
        Queue inventario = colaConDlq(INVENTARIO_QUEUE, INVENTARIO_DLQ);
        Queue auditoria = colaConDlq(AUDITORIA_QUEUE, AUDITORIA_DLQ);
        Queue notificacionDlq = QueueBuilder.durable(NOTIFICACION_DLQ).build();
        Queue inventarioDlq = QueueBuilder.durable(INVENTARIO_DLQ).build();
        Queue auditoriaDlq = QueueBuilder.durable(AUDITORIA_DLQ).build();

        return new Declarables(
                direct, topic, dlx,
                notificacion, inventario, auditoria,
                notificacionDlq, inventarioDlq, auditoriaDlq,
                BindingBuilder.bind(notificacion).to(direct).with(PEDIDO_CREADO_KEY),
                BindingBuilder.bind(inventario).to(topic).with("pedido.*"),
                BindingBuilder.bind(auditoria).to(topic).with("pedido.#"),
                BindingBuilder.bind(notificacionDlq).to(dlx).with(NOTIFICACION_DLQ),
                BindingBuilder.bind(inventarioDlq).to(dlx).with(INVENTARIO_DLQ),
                BindingBuilder.bind(auditoriaDlq).to(dlx).with(AUDITORIA_DLQ)
        );
    }

    private Queue colaConDlq(String nombre, String routingKeyDlq) {
        return QueueBuilder.durable(nombre)
                .deadLetterExchange(DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(routingKeyDlq)
                .build();
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
