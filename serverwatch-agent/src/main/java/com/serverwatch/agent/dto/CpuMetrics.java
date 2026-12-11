package com.serverwatch.agent.dto;

public record CpuMetrics(

        String modelName,
        int physicalCoreCount,
        int logicalCoreCount,
        double usage

) {}