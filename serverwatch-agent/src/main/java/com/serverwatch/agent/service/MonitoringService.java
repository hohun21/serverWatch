
package com.serverwatch.agent.service;

import com.serverwatch.agent.collector.*;
import com.serverwatch.agent.dto.SystemMetrics;
import oshi.SystemInfo;

import java.time.Instant;

public class MonitoringService {

    private final CpuCollector cpuCollector;
    private final MemoryCollector memoryCollector;
    private final DiskCollector diskCollector;
    private final NetworkCollector networkCollector;
    private final SystemCollector systemCollector;
    private final ProcessCollector processCollector;

    public MonitoringService(SystemInfo systemInfo) {

        this.cpuCollector = new CpuCollector(systemInfo);
        this.memoryCollector = new MemoryCollector(systemInfo);
        this.diskCollector = new DiskCollector(systemInfo);
        this.networkCollector = new NetworkCollector(systemInfo);
        this.systemCollector = new SystemCollector(systemInfo);
        this.processCollector = new ProcessCollector(systemInfo);
    }

    public SystemMetrics collect() {

        return new SystemMetrics(
                Instant.now(),
                systemCollector.collect(),
                cpuCollector.collect(),
                memoryCollector.collect(),
                diskCollector.collect(),
                networkCollector.collect(),
                processCollector.collect()
        );
    }
}
