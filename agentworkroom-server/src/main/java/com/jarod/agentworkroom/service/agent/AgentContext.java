package com.jarod.agentworkroom.service.agent;

import java.util.Set;

import lombok.Data;

@Data
public class AgentContext {
	private String workspacePath;
	private String workroomPath;
	private Set<Long> kownledgeIds;
	private Long channelProviderId;
}
