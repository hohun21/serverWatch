package com.serverwatch.agent.identity;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

public class AgentIdentity {

    private static final Path ID_PATH =
            Path.of("data", "agent.id");

    public String loadOrCreate(){
        try {
            if (Files.exists(ID_PATH)) {

                String agentId = Files.readString(
                        ID_PATH,
                        StandardCharsets.UTF_8
                ).trim();
                // UUID 형식 검증
                UUID.fromString(agentId);

                return agentId;
            }
            Files.createDirectories(ID_PATH.getParent());

            String agentId = UUID.randomUUID().toString();

            Files.writeString(
                    ID_PATH,
                    agentId,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE_NEW
            );

            return agentId;
        } catch (IOException | IllegalArgumentException e) {
            throw new IllegalStateException(
                    "Failed to load or create agent ID",
                    e
            );
        }
    }
}
