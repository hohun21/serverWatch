package com.serverwatch.agent.dto;

import java.time.Instant;
import java.util.List;

public record SystemMetrics (
        Instant collectedAt,

        SystemInfoMetrics systemInfo,

        CpuMetrics cpu,

        MemoryMetrics memory,

        List<DiskMetrics> disk,

        List<NetworkMetrics> networks,

        List<ProcessMetrics> processes
){}
