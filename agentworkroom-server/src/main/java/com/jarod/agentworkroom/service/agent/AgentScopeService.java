package com.jarod.agentworkroom.service.agent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.jarod.agentworkroom.model.Llm;
import com.jarod.agentworkroom.model.LlmModel;

import io.agentscope.core.embedding.EmbeddingModel;
import io.agentscope.core.embedding.dashscope.DashScopeTextEmbedding;
import io.agentscope.core.embedding.ollama.OllamaTextEmbedding;
import io.agentscope.core.embedding.openai.OpenAITextEmbedding;
import io.agentscope.core.model.ChatModelBase;
import io.agentscope.core.model.GenerateOptions;
import io.agentscope.core.model.ModelRegistry;
import io.agentscope.extensions.model.anthropic.AnthropicChatModel;
import io.agentscope.extensions.model.dashscope.DashScopeChatModel;
import io.agentscope.extensions.model.gemini.GeminiChatModel;
import io.agentscope.extensions.model.ollama.OllamaChatModel;
import io.agentscope.extensions.model.ollama.options.OllamaOptions;
import io.agentscope.extensions.model.openai.OpenAIChatModel;

@Service
public class AgentScopeService {
	private Set<String> registeredSet=new HashSet<>();
	private Map<String,EmbeddingModel> embeddingModelMap=new HashMap<>();
	public void register(Llm llm,LlmModel llmModel,Double temperature,Double topP) {
		String name=this.buildModelName(llm, llmModel, temperature, topP);
		synchronized (registeredSet) {
			if (!registeredSet.contains(name)) {
				ChatModelBase model = this.buildChatModel(llm, llmModel, temperature, topP);
				ModelRegistry.register(name, model);
			}
		}
	}
	/** 生成模型注册名，包含温度/Top-P 以区分同一模型的不同生成参数 */
	public String buildModelName(Llm llm,LlmModel llmModel,Double temperature,Double topP) {
		return llm.getProvider()+":"+llmModel.getModelId()+":"+temperature+":"+topP;
	}
	public EmbeddingModel buildEmbeddingModel(Llm llm,LlmModel llmModel) {
		String key=llm.getBaseUrl()+llmModel.getModelId();
		EmbeddingModel model = embeddingModelMap.get(key);
		if (model==null) {
			synchronized(embeddingModelMap) {
				model = embeddingModelMap.get(key);
				if (model==null) {
					switch(llm.getProvider()) {
					case "ollama":
						model=OllamaTextEmbedding.builder().baseUrl(llm.getBaseUrl()).modelName(llmModel.getModelId()).build();
						break;
					case "dashscope":
						model=DashScopeTextEmbedding.builder().apiKey(llm.getApiKey()).baseUrl(llm.getBaseUrl()).modelName(llmModel.getModelId()).build();
						break;
					default:
						model=OpenAITextEmbedding.builder().apiKey(llm.getApiKey()).baseUrl(llm.getBaseUrl()).modelName(llmModel.getModelId()).build();
						break;
					}
					embeddingModelMap.put(key, model);
				}
			}
		}
		return model;
	}
	public ChatModelBase buildChatModel(Llm llm,LlmModel llmModel,Double temperature,Double topP) {
		ChatModelBase model = null;
		
		GenerateOptions options=null;
		if (!"ollama".equals(llm.getProvider())) {
			GenerateOptions.Builder optionsBuilder=GenerateOptions.builder();
			if (topP!=null) {
				optionsBuilder.topP(topP);
			}
			if (temperature!=null) {
				optionsBuilder.temperature(temperature);
			}
			options=optionsBuilder.build();
		}
		
		switch(llm.getProvider()) {
		case "ollama":
			OllamaOptions ollamaOptions=new OllamaOptions();
			if (topP!=null) {
				ollamaOptions.setTopP(topP);
			}
			if (temperature!=null) {
				ollamaOptions.setTemperature(temperature);
			}
			model=OllamaChatModel.builder().baseUrl(llm.getBaseUrl()).modelName(llmModel.getModelId()).defaultOptions(ollamaOptions).build();
			break;
		case "gemini":
			model=GeminiChatModel.builder().apiKey(llm.getApiKey()).baseUrl(llm.getBaseUrl()).modelName(llmModel.getModelId()).defaultOptions(options).build();
			break;
		case "anthropic":
			model=AnthropicChatModel.builder().apiKey(llm.getApiKey()).baseUrl(llm.getBaseUrl()).modelName(llmModel.getModelId()).defaultOptions(options).build();
			break;
		case "dashscope":
			model=DashScopeChatModel.builder().apiKey(llm.getApiKey()).baseUrl(llm.getBaseUrl()).modelName(llmModel.getModelId()).defaultOptions(options).build();
			break;
		default:
			model=OpenAIChatModel.builder().apiKey(llm.getApiKey()).baseUrl(llm.getBaseUrl()).modelName(llmModel.getModelId()).generateOptions(options).build();
			break;
		}
		return model;
	}
}