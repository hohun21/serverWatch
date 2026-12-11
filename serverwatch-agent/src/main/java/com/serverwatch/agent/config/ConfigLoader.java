package com.serverwatch.agent.config;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class ConfigLoader {

    private static final Path CONFIG_PATH =
            Path.of("config", "agent.properties");

    public AgentConfig load() {
        Properties properties = new Properties();

        try(Reader reader = Files.newBufferedReader(
                CONFIG_PATH,
                StandardCharsets.UTF_8
        )) {
            properties.load(reader);
        } catch (IOException e){

            throw new IllegalStateException(
                    "Failed to load config : "
                    + CONFIG_PATH.toAbsolutePath(),
                    e
            );
        }

        String agentName = properties.getProperty(
                "agent.name", "Default Server"
        );

        long collectInterval = Long.parseLong(
                properties.getProperty(
                        "agent.collect-interval", "5000"
                )
        );

        String serverUrl = properties.getProperty(
                "server.url","http://localhost:8080"
        );

        if(collectInterval < 1000) {
            throw new IllegalArgumentException(
                    "Collect interval must be at least 1000ms"
            );
        }

        return new AgentConfig(
                agentName,
                collectInterval,
                serverUrl

        );
    }
}
