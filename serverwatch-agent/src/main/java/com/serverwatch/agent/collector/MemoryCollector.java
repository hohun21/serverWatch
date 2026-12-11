package com.serverwatch.agent.collector;

import com.serverwatch.agent.dto.MemoryMetrics;
import oshi.SystemInfo;
import oshi.hardware.GlobalMemory;

public class MemoryCollector {

    private final GlobalMemory memory;

    public MemoryCollector(SystemInfo systemInfo) {
        this.memory = systemInfo
                .getHardware()
                .getMemory();
    }

    public MemoryMetrics collect() {

        long total = memory.getTotal();
        long available = memory.getAvailable();
        long used = total - available;

        double usage = total > 0
                ? (double) used / total * 100
                : 0;

        return new MemoryMetrics(
                total,
                used,
                available,
                usage
        );
    }
}