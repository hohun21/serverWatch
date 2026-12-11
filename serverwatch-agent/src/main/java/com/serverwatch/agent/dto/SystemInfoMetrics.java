package com.serverwatch.agent.dto;

import java.time.Instant;

public record SystemInfoMetrics(

        String hostname,
        String osName,
        String osVersion,
        String architecture,
        Instant bootTime,
        long uptimeSeconds
) {}
