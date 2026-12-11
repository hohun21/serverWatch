package com.serverwatch.agent.dto;

public record NetworkMetrics(

        String name,
        String displayName,
        long bytesReceived,
        long bytesSent,
        double downloadBytesPerSecond,
        double uploadBytesPerSecond

) {}