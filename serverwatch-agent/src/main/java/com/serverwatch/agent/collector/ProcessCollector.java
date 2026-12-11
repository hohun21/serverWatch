package com.serverwatch.agent.collector;

import com.serverwatch.agent.dto.ProcessMetrics;
import oshi.SystemInfo;
import oshi.software.os.OSProcess;
import oshi.software.os.OperatingSystem;

import java.util.Comparator;
import java.util.List;

public class ProcessCollector {

    private final OperatingSystem os;
    private final int logicalProcessorCount;

    public ProcessCollector(SystemInfo systemInfo) {

        this.os = systemInfo.getOperatingSystem();

        this.logicalProcessorCount =
                systemInfo.getHardware().getProcessor().getLogicalProcessorCount();
    }

    public List<ProcessMetrics> collect(){

        return os.getProcesses()
                .stream().map(this::toMetrics)
                .sorted(
                        Comparator.comparingLong(
                                ProcessMetrics::memoryUsed
                        ).reversed()
                )
                .limit(10)
                .toList();
    }

    private ProcessMetrics toMetrics(OSProcess process){
        double cpuUsage =
                process.getProcessCpuLoadCumulative() *100 / logicalProcessorCount;

        return new ProcessMetrics(
                process.getProcessID(),
                process.getName(),
                cpuUsage,
                process.getResidentMemory(),
                process.getThreadCount(),
                process.getState().name(),
                process.getUpTime()
        );
    }
}
