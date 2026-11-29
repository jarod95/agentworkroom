package com.jarod.agentworkroom.bean.agentscope;

import java.util.ArrayList;
import java.util.List;

import io.agentscope.core.message.ToolUseBlock;
import io.agentscope.harness.agent.HarnessAgent;
import lombok.Data;

@Data
public class HarnessAgentHolder {
	private Long workChatId;
	private HarnessAgent agent;
	private long createAt=0l;
	private List<ToolUseBlock> pendingToolCalls = new ArrayList<>();
	public HarnessAgentHolder(Long workChatId, HarnessAgent agent) {
		this.workChatId = workChatId;
		this.agent = agent;
	}
	
}