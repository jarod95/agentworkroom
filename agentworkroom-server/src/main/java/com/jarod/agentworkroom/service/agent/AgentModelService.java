package com.jarod.agentworkroom.service.agent;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jarod.agentworkroom.model.Llm;
import com.jarod.agentworkroom.service.LlmService;

import io.agentscope.core.credential.CredentialBase;
import io.agentscope.core.credential.ModelCard;
import io.agentscope.extensions.model.anthropic.credential.AnthropicCredential;
import io.agentscope.extensions.model.dashscope.credential.DashScopeCredential;
import io.agentscope.extensions.model.gemini.credential.GeminiCredential;
import io.agentscope.extensions.model.ollama.credential.OllamaCredential;
import io.agentscope.extensions.model.openai.credential.OpenAICredential;

@Service
public class AgentModelService {
	@Autowired
	private LlmService llmService;
	
	public CredentialBase getCredential(Long llmId) {
		CredentialBase credential=null;
		Llm llm=llmService.findById(llmId);
		switch(llm.getProvider()) {
		case "ollama":
			credential=OllamaCredential.builder().host(llm.getBaseUrl()).build();
			break;
		case "gemini":
			credential=GeminiCredential.builder().apiKey(llm.getApiKey()).build();
			break;
		case "anthropic":
			credential=AnthropicCredential.builder().baseUrl(llm.getBaseUrl()).apiKey(llm.getApiKey()).build();
			break;
		case "dashscope":
			credential=DashScopeCredential.builder().baseUrl(llm.getBaseUrl()).apiKey(llm.getApiKey()).build();
			break;
		default:
			credential=OpenAICredential.builder().baseUrl(llm.getBaseUrl()).apiKey(llm.getApiKey()).build();
			break;
		}
		return credential;
	}
	
	public List<ModelCard> getModelCardsByLlmId(Long llmId) {
		CredentialBase credential=this.getCredential(llmId);
		return credential.listModels().block();
	}
}