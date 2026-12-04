package com.jarod.agentworkroom.service.agent.discover;

import com.jarod.agentworkroom.model.Llm;
import com.jarod.agentworkroom.model.LlmModel;
import com.jarod.agentworkroom.service.LlmService;

import java.util.List;

import org.springframework.stereotype.Service;

/**
 * 模型能力查询统一入口。业务层只需提供 Provider、URL、API Key。
 */
@Service
public class ModelCapabilityService {
	private LlmService llmService;
    private final ModelCapabilityProvider modelCapabilityProvider;

    public ModelCapabilityService(LlmService llmService) {
    	this.modelCapabilityProvider = new ModelCapabilityProvider();
    	this.llmService = llmService;
    }

    public List<LlmModel> discover(Long llmId) {
    	Llm llm=llmService.findById(llmId);
    	return this.discover(llm);
    }

    public List<LlmModel> discover(Llm llm) {
    	return this.discover(llm.getProvider(), llm.getBaseUrl(), llm.getApiKey(), llm.getId());
    }
    /** 支持传入字符串 Provider，便于从配置文件读取。 */
    public List<LlmModel> discover(String provider, String url, String apiKey, Long llmId) {
        if (provider == null || provider.isBlank()) throw new IllegalArgumentException("provider 不能为空");
        return modelCapabilityProvider.query(provider, url, apiKey, llmId);
    }
}
