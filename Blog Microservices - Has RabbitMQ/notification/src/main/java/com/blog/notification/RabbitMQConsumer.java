package com.blog.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RabbitMQConsumer {

    @RabbitListener(queues = "${spring.rabbitmq.template.default-receive-queue}" )
    public void consumeComment(CommentResponse commentResponse){
        log.info("RabbitMQConsumer consume comment");
        log.info(String.valueOf(commentResponse));

    }
}
