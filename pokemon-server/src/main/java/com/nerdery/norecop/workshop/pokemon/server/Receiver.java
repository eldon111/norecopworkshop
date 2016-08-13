package com.nerdery.norecop.workshop.pokemon.server;

import org.apache.commons.logging.Log;
import org.apache.log4j.Logger;
import org.springframework.amqp.core.Message;

import java.util.concurrent.CountDownLatch;

public class Receiver {
    private static final Logger LOG = Logger.getLogger(Receiver.class);

    private CountDownLatch latch = new CountDownLatch(1);

    public void receiveMessage(Message message) {
        LOG.info("Received <" + message + ">");
        LOG.info(new String(message.getBody()));
        latch.countDown();
    }

    public CountDownLatch getLatch() {
        return latch;
    }

}