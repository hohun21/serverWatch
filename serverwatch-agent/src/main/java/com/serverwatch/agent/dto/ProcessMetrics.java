package com.serverwatch.agent.dto;

public record ProcessMetrics(
    int pid,
    String name,
    double cpuUsage,
    long memoryUsed,
    int threadCount,
    String state,
    long uptimeMillis
) {}
