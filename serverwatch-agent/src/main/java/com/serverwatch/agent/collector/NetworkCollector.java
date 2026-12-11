
package com.serverwatch.agent.collector;

import com.serverwatch.agent.dto.NetworkMetrics;
import oshi.SystemInfo;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.hardware.NetworkIF;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class NetworkCollector {

    private final HardwareAbstractionLayer hardware;

    private final Map<String, NetworkSnapshot> previousSnapshots
            = new HashMap<>();

    public NetworkCollector(SystemInfo systemInfo) {
        this.hardware = systemInfo.getHardware();
    }

    public List<NetworkMetrics> collect() {

        return hardware.getNetworkIFs()
                .stream()
                .filter(this::isValidInterface)
                .filter(NetworkIF::updateAttributes)
                .map(this::toMetrics)
                .toList();
    }

    private boolean isValidInterface(NetworkIF networkIF) {
        String name = networkIF.getDisplayName()
                .toLowerCase(Locale.ROOT);

        return !name.contains("filter")
                && !name.contains("scheduler")
                && !name.contains("firewall")
                && !name.contains("wi-fi direct");
    }

    private NetworkMetrics toMetrics(NetworkIF network) {

        String name = network.getName();

        long received = network.getBytesRecv();
        long sent = network.getBytesSent();

        long currentTime = System.nanoTime();

        NetworkSnapshot previous =
                previousSnapshots.get(name);

        double downloadSpeed = 0;
        double uploadSpeed = 0;

        if (previous != null) {

            double elapsedSeconds =
                    (currentTime - previous.timestamp())
                            / 1_000_000_000.0;

            if (elapsedSeconds > 0) {

                downloadSpeed = Math.max(
                        0,
                        received - previous.received()
                ) / elapsedSeconds;

                uploadSpeed = Math.max(
                        0,
                        sent - previous.sent()
                ) / elapsedSeconds;
            }
        }

        previousSnapshots.put(
                name,
                new NetworkSnapshot(
                        received,
                        sent,
                        currentTime
                )
        );

        return new NetworkMetrics(
                name,
                network.getDisplayName(),
                received,
                sent,
                downloadSpeed,
                uploadSpeed
        );
    }

    private record NetworkSnapshot(
            long received,
            long sent,
            long timestamp
    ) {}
}
