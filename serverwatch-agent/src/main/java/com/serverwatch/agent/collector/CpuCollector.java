package com.serverwatch.agent.collector;

import com.serverwatch.agent.dto.CpuMetrics;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;

public class CpuCollector {

    private final CentralProcessor processor;

    public CpuCollector(SystemInfo systemInfo) {
        this.processor = systemInfo
                .getHardware()
                .getProcessor();
    }

    public CpuMetrics collect() {

        String modelName = processor
                .getProcessorIdentifier()
                .getName()
                .trim();

        int physicalCoreCount =
                processor.getPhysicalProcessorCount();

        int logicalCoreCount =
                processor.getLogicalProcessorCount();

        double usage =
                processor.getSystemCpuLoad(1000L) * 100;

        return new CpuMetrics(
                modelName,
                physicalCoreCount,
                logicalCoreCount,
                usage
        );
    }
}