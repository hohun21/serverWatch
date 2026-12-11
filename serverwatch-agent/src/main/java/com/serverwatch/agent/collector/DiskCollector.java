
package com.serverwatch.agent.collector;

import com.serverwatch.agent.dto.DiskMetrics;
import oshi.SystemInfo;
import oshi.software.os.OSFileStore;
import oshi.software.os.FileSystem;

import java.util.List;

public class DiskCollector {

    private final FileSystem fileSystem;

    public DiskCollector(SystemInfo systemInfo) {

        this.fileSystem = systemInfo
                .getOperatingSystem()
                .getFileSystem();
    }

    public List<DiskMetrics> collect() {

        return fileSystem.getFileStores()
                .stream()
                .filter(store -> store.getTotalSpace() > 0)
                .map(this::toMetrics)
                .toList();
    }

    private DiskMetrics toMetrics(OSFileStore store) {

        long total = store.getTotalSpace();
        long available = store.getUsableSpace();
        long used = total - available;

        double usage = total > 0
                ? (double) used / total * 100
                : 0;

        return new DiskMetrics(
                store.getName(),
                store.getMount(),
                store.getType(),
                total,
                used,
                available,
                usage
        );
    }
}
