package com.portfolio.ticketing.events.infrastructure.configuration;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.portfolio.ticketing.events.application.command.CancelEventHandler;
import com.portfolio.ticketing.events.application.command.CompleteEventHandler;
import com.portfolio.ticketing.events.application.command.PublishEventHandler;
import com.portfolio.ticketing.events.domain.event.EventRepository;

@Configuration
public class EventConfiguration {

    @Bean
    public CancelEventHandler cancelEventHandler(EventRepository eventAdapter) {
        return new CancelEventHandler(eventAdapter);
    }

    @Bean
    public PublishEventHandler publishEventHandler(EventRepository eventAdapter) {
        return new PublishEventHandler(eventAdapter);
    }

    @Bean
    public CompleteEventHandler completeEventHandler(EventRepository eventAdapter, Clock clock) {
        return new CompleteEventHandler(eventAdapter, clock);
    }
}
