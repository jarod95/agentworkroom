package com.jarod.agentworkroom.service.agent;

import java.util.HashSet;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.jarod.agentworkroom.model.Llm;
import com.jarod.agentworkroom.model.LlmModel;

import io.agentscope.core.model.ChatModelBase;
import io.agentscope.core.model.ModelRegistry;
import io.agentscope.extensions.model.anthropic.AnthropicChatModel;
import io.agentscope.extensions.model.dashscope.DashScopeChatModel;
import io.agentscope.extensions.model.gemini.GeminiChatModel;
import io.agentscope.extensions.model.ollama.OllamaChatModel;
import io.agentscope.extensions.model.openai.OpenAIChatModel;

@Service
public class AgentScopeService {
	private Set<String> registeredSet=new HashSet<>();
	public void register(Llm llm,LlmModel llmModel) {
		String key=llm.getProvider()+llm.getBaseUrl()+llmModel.getModelId();
		synchronized (registeredSet) {
			if (!registeredSet.contains(key)) {
				ChatModelBase model = this.buildChatModel(llm, llmModel);
				ModelRegistry.register(llm.getProvider()+":"+llmModel.getModelId(), model);
			}
		}
	}
	
	public ChatModelBase buildChatModel(Llm llm,LlmModel llmModel) {
		ChatModelBase model = null;
		switch(llm.getProvider()) {
		case "ollama":
			model=OllamaChatModel.builder().baseUrl(llm.getBaseUrl()).modelName(llmModel.getModelId()).build();
			break;
		case "gemini":
			model=GeminiChatModel.builder().apiKey(llm.getApiKey()).baseUrl(llm.getBaseUrl()).modelName(llmModel.getModelId()).build();
			break;
		case "anthropic":
			model=AnthropicChatModel.builder().apiKey(llm.getApiKey()).baseUrl(llm.getBaseUrl()).modelName(llmModel.getModelId()).build();
			break;
		case "dashscope":
			model=DashScopeChatModel.builder().apiKey(llm.getApiKey()).baseUrl(llm.getBaseUrl()).modelName(llmModel.getModelId()).build();
			break;
		default:
			model=OpenAIChatModel.builder().apiKey(llm.getApiKey()).baseUrl(llm.getBaseUrl()).modelName(llmModel.getModelId()).build();
			break;
		}
		return model;
	}
}