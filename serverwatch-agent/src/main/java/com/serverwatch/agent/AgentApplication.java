
package com.serverwatch.agent;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.serverwatch.agent.config.AgentConfig;
import com.serverwatch.agent.config.ConfigLoader;
import com.serverwatch.agent.dto.SystemMetrics;
import com.serverwatch.agent.identity.AgentIdentity;
import com.serverwatch.agent.service.MonitoringService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import oshi.SystemInfo;

public class AgentApplication {
    // logging
    private static final Logger log =
            LoggerFactory.getLogger(AgentApplication.class);

    public static void main(String[] args) throws Exception {

        ConfigLoader configLoader = new ConfigLoader();
        AgentConfig config = configLoader.load();

        AgentIdentity agentIdentity = new AgentIdentity();
        String agentId = agentIdentity.loadOrCreate();

        SystemInfo systemInfo = new SystemInfo();

        MonitoringService monitoringService =
                new MonitoringService(systemInfo);

        ObjectMapper objectMapper = new ObjectMapper();

        objectMapper.registerModule(new JavaTimeModule());

        objectMapper.disable(
                SerializationFeature.WRITE_DATES_AS_TIMESTAMPS
        );

        System.out.println("===============================");
        log.info("ServerWatch Agent Started");
        log.info("Agent ID: {}", agentId);
        log.info("Agent Name: {}", config.agentName());
        log.info("Server URL: {}", config.serverUrl());
        log.info("Collect Interval: {}ms", config.collectInterval());
        System.out.println("===============================");

        while (!Thread.currentThread().isInterrupted()) {

            long startTime = System.nanoTime();

            try {

                SystemMetrics metrics = monitoringService.collect();

                String json = objectMapper.writeValueAsString(metrics);

                log.info("Metrics: {}", json);

            } catch (Exception e) {

                log.error("Failed to collect or serialize metrics", e);
            }

            long elapsedTime =
                    (System.nanoTime() - startTime) / 1_000_000;

            long sleepTime = Math.max(
                    0,
                    config.collectInterval() - elapsedTime
            );

            try {

                Thread.sleep(sleepTime);

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

                log.info("Agent interrupted");

                break;
            }
        }

        log.info("ServerWatch Agent Stopped");
    }
}
