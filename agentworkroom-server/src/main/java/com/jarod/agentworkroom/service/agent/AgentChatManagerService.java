package com.jarod.agentworkroom.service.agent;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.jarod.agentworkroom.bean.agentscope.ReActAgentHolder;
import com.jarod.agentworkroom.model.AgentChat;
import com.jarod.agentworkroom.model.Llm;
import com.jarod.agentworkroom.model.LlmModel;
import com.jarod.agentworkroom.repository.AgentChatRepository;
import com.jarod.agentworkroom.repository.LlmModelRepository;
import com.jarod.agentworkroom.repository.LlmRepository;

import cn.hutool.core.io.FileUtil;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.state.JsonFileAgentStateStore;
import io.agentscope.core.tool.Toolkit;
import io.agentscope.core.tool.builtin.TodoTools;

@Service
public class AgentChatManagerService {
    @Autowired
    private AgentChatRepository agentChatRepository;

    @Autowired
    private LlmRepository llmRepository;
    @Autowired
    private LlmModelRepository llmModelRepository;
    
    @Autowired
    private AgentScopeService agentScopeService;
	
	private Map<Long,ReActAgentHolder> agentMap=new HashMap<>();
	public ReActAgent getAgent(Long agentChatId) {
		synchronized (this) {
			ReActAgentHolder agent=agentMap.get(agentChatId);
			if (agent==null) {
				agent=new ReActAgentHolder(agentChatId, this.buildAgent(agentChatId));
				agentMap.put(agentChatId, agent);
			}
			return agent.getReActAgent();
		}
	}
	private Path getPath(Long agentChatId) {
		Path path=Paths.get("./.agentscope/agentchat/sessions_"+agentChatId);
		return path;
	}
	private ReActAgent buildAgent(Long agentChatId) {
		AgentChat agentChat=agentChatRepository.findById(agentChatId).get();
		LlmModel llmModel=llmModelRepository.findById(agentChat.getLlmModelId()).get();
		Llm llm=llmRepository.findById(llmModel.getLlmId()).get();
		
		agentScopeService.register(llm, llmModel);
		
		Toolkit toolkit = new Toolkit();
		toolkit.registerTool(new TodoTools());
		ReActAgent agent =
		      ReActAgent.builder()
		                .name("agent")
		                .sysPrompt(agentChat.getPrompt())
		                .model(llm.getProvider()+":"+llmModel.getModelId())
		                .toolkit(toolkit)
		                .stateStore(new JsonFileAgentStateStore(
		                        this.getPath(agentChatId)))
		                .build();
		return agent;
	}
	public void removeAgent(Long agentChatId) {
		synchronized (this) {
			ReActAgentHolder agent=agentMap.remove(agentChatId);
			if (agent!=null) {
				agent.getReActAgent().close();
				Path path=this.getPath(agentChatId);
				FileUtil.del(path);
			}
		}
	}
	
	@Scheduled(fixedDelay = 60000)
	public void takecare() {
		long time=System.currentTimeMillis();
		List<ReActAgentHolder> expireds=agentMap.values().stream().filter(el -> el.isExpired(time)).collect(Collectors.toList());
		for (ReActAgentHolder agentHolder:expireds) {
			removeAgent(agentHolder.getAgentChatId());
		}
	}
}