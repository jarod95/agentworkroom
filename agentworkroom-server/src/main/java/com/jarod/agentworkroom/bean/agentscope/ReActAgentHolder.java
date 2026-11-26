package com.jarod.agentworkroom.bean.agentscope;

import io.agentscope.core.ReActAgent;
import lombok.Data;

@Data
public class ReActAgentHolder {
	private Long agentChatId;
	private ReActAgent agent;
	private long createAt=0l;
	
	public ReActAgentHolder(Long agentChatId, ReActAgent agent) {
		this.agentChatId = agentChatId;
		this.agent = agent;
	}
	
	public boolean isExpired(long time) {
		return (time-createAt)>3600000;
	}
}