package com.jarod.agentworkroom.bean.agentscope;

import io.agentscope.harness.agent.HarnessAgent;
import lombok.Data;

@Data
public class HarnessAgentHolder {
	private Long workChatId;
	private HarnessAgent agent;
	private long createAt=0l;
	
	public HarnessAgentHolder(Long workChatId, HarnessAgent agent) {
		this.workChatId = workChatId;
		this.agent = agent;
	}
}