package com.jarod.agentworkroom.bean.agentscope;

import io.agentscope.core.ReActAgent;
import lombok.Data;

@Data
public class ReActAgentHolder {
	private Long agentChatId;
	private ReActAgent reActAgent;
	private long createAt=0l;
	
	public ReActAgentHolder(Long agentChatId, ReActAgent reActAgent) {
		this.reActAgent = reActAgent;
	}
	
	public boolean isExpired(long time) {
		return (time-createAt)>600000;
	}
}