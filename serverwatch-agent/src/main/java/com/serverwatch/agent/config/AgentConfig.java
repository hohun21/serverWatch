package com.serverwatch.agent.config;

public record AgentConfig (

        String agentName,
        long collectInterval,
        String serverUrl
){
}
