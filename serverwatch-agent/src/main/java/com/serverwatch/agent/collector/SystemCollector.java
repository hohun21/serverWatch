package com.serverwatch.agent.collector;

import com.serverwatch.agent.dto.SystemInfoMetrics;
import oshi.SystemInfo;
import oshi.software.os.OperatingSystem;

import java.time.Instant;

public class SystemCollector {

    private final OperatingSystem os;

    public SystemCollector(SystemInfo systemInfo) {
        this.os = systemInfo.getOperatingSystem();
    }

    public SystemInfoMetrics collect(){

        String hostname = os.getNetworkParams().getHostName();

        String osName = System.getProperty("os.name");

        String osversion = os.getVersionInfo().getVersion();

        String architecture = System.getProperty("os.arch");

        Instant bootTime = Instant.ofEpochSecond(
                os.getSystemBootTime()
        );

        long uptimeSeconds = os.getSystemUptime();

        return new SystemInfoMetrics(
                hostname,
                osName,
                osversion,
                architecture,
                bootTime,
                uptimeSeconds
        );

    }

}
