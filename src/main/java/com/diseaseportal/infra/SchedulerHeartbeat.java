package com.diseaseportal.infra;

import java.time.ZonedDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SchedulerHeartbeat {
private static final Logger log = LoggerFactory.getLogger(SchedulerHeartbeat.class);

// Runs every 30 seconds, starting 5 seconds after startup
@Scheduled(initialDelayString = "PT5S", fixedRateString = "PT30S")
public void tick() {
log.info("Scheduler OK at {}", ZonedDateTime.now());
}
}