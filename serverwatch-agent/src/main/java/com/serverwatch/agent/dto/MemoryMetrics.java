package com.serverwatch.agent.dto;

public record MemoryMetrics(

        long total,
        long used,
        long available,
        double usage

) {}