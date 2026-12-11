package com.serverwatch.agent.dto;

public record DiskMetrics(

        String name,
        String mount,
        String fileSystem,
        long total,
        long used,
        long available,
        double usage

) {}