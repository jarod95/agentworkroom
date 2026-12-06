package com.jarod.agentworkroom.service.agent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.jarod.agentworkroom.model.Llm;
import com.jarod.agentworkroom.model.LlmModel;

import cn.hutool.json.JSONUtil;
/*import io.agentscope.core.embedding.EmbeddingModel;
import io.agentscope.core.embedding.dashscope.DashScopeTextEmbedding;
import io.agentscope.core.embedding.ollama.OllamaTextEmbedding;
import io.agentscope.core.embedding.openai.OpenAITextEmbedding;*/
import io.agentscope.core.event.AgentEvent;
import io.agentscope.core.event.AgentResultEvent;
import io.agentscope.core.event.HintBlockEvent;
import io.agentscope.core.event.TextBlockDeltaEvent;
import io.agentscope.core.event.TextBlockEndEvent;
import io.agentscope.core.event.TextBlockStartEvent;
import io.agentscope.core.event.ThinkingBlockDeltaEvent;
import io.agentscope.core.event.ThinkingBlockEndEvent;
import io.agentscope.core.event.ThinkingBlockStartEvent;
import io.agentscope.core.event.ToolCallDeltaEvent;
import io.agentscope.core.event.ToolCallEndEvent;
import io.agentscope.core.event.ToolCallStartEvent;
import io.agentscope.core.event.ToolResultDataDeltaEvent;
import io.agentscope.core.event.ToolResultEndEvent;
import io.agentscope.core.event.ToolResultStartEvent;
import io.agentscope.core.event.ToolResultTextDeltaEvent;
import io.agentscope.core.message.ContentBlock;
import io.agentscope.core.message.HintBlock;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.TextBlock;
import io.agentscope.core.message.ThinkingBlock;
import io.agentscope.core.message.ToolResultBlock;
import io.agentscope.core.message.ToolUseBlock;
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
	private Set<String> registedModel=new HashSet<>();
	
	public String register(Llm llm,LlmModel llmModel) {
		String name=llm.getProvider()+":"+llmModel.getModelId();
		if (!registedModel.contains(name)) {
			ChatModelBase model=this.buildChatModel(llm, llmModel, null, null);
			ModelRegistry.register(name, model);
		}
		return name;
	}
	
	/*public EmbeddingModel buildEmbeddingModel(Llm llm,LlmModel llmModel) {
		EmbeddingModel model = null;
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
		return model;
	}*/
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
		int contextWindow=llmModel.getContextWindow()==null?-1:llmModel.getContextWindow();
		switch(llm.getProvider()) {
		case "ollama":
			OllamaOptions ollamaOptions=new OllamaOptions();
			if (topP!=null) {
				ollamaOptions.setTopP(topP);
			}
			if (temperature!=null) {
				ollamaOptions.setTemperature(temperature);
			}
			model=OllamaChatModel.builder().baseUrl(llm.getBaseUrl()).contextWindowSize(contextWindow).modelName(llmModel.getModelId()).defaultOptions(ollamaOptions).build();
			break;
		case "gemini":
			model=GeminiChatModel.builder().apiKey(llm.getApiKey()).baseUrl(llm.getBaseUrl()).contextWindowSize(contextWindow).modelName(llmModel.getModelId()).defaultOptions(options).build();
			break;
		case "anthropic":
			model=AnthropicChatModel.builder().apiKey(llm.getApiKey()).baseUrl(llm.getBaseUrl()).contextWindowSize(contextWindow).modelName(llmModel.getModelId()).defaultOptions(options).build();
			break;
		case "dashscope":
			model=DashScopeChatModel.builder().apiKey(llm.getApiKey()).baseUrl(llm.getBaseUrl()).contextWindowSize(contextWindow).modelName(llmModel.getModelId()).defaultOptions(options).build();
			break;
		default:
			model=OpenAIChatModel.builder().apiKey(llm.getApiKey()).baseUrl(llm.getBaseUrl()).contextWindowSize(contextWindow).modelName(llmModel.getModelId()).generateOptions(options).build();
			break;
		}
		return model;
	}

	/*
	 * 将HarnessAgent的streamEvents捕获，全部写入到contentBlocks集合中。
	 * 事件按 Start → Delta* → End 流式到达，accumulator 用于在多次调用之间累积中间状态。
	 *
	 * @param contentBlocks 最终累积的 ContentBlock 列表（按事件顺序追加）
	 * @param accumulator   跨事件调用的中间状态（key 前缀区分类型，value 为 StringBuilder 或 Map）
	 * @param event         当前流式事件
	 */
	public void addContentBlock(List<ContentBlock> contentBlocks, Map<String, Object> accumulator, AgentEvent event) {
		if (event == null) return;

		// ── TextBlock: Start → Delta* → End ──
		if (event instanceof TextBlockStartEvent) {
			String blockId = ((TextBlockStartEvent) event).getBlockId();
			accumulator.put("text_" + blockId, new StringBuilder());

		} else if (event instanceof TextBlockDeltaEvent) {
			TextBlockDeltaEvent e = (TextBlockDeltaEvent) event;
			String key = "text_" + e.getBlockId();
			StringBuilder sb = (StringBuilder) accumulator.get(key);
			if (sb == null) {
				sb = new StringBuilder();
				accumulator.put(key, sb);
			}
			if (e.getDelta() != null) sb.append(e.getDelta());

		} else if (event instanceof TextBlockEndEvent) {
			TextBlockEndEvent e = (TextBlockEndEvent) event;
			String key = "text_" + e.getBlockId();
			StringBuilder sb = (StringBuilder) accumulator.remove(key);
			if (sb != null) {
				contentBlocks.add(TextBlock.builder().text(sb.toString()).build());
			}

		// ── ThinkingBlock: Start → Delta* → End ──
		} else if (event instanceof ThinkingBlockStartEvent) {
			String blockId = ((ThinkingBlockStartEvent) event).getBlockId();
			accumulator.put("thinking_" + blockId, new StringBuilder());

		} else if (event instanceof ThinkingBlockDeltaEvent) {
			ThinkingBlockDeltaEvent e = (ThinkingBlockDeltaEvent) event;
			String key = "thinking_" + e.getBlockId();
			StringBuilder sb = (StringBuilder) accumulator.get(key);
			if (sb == null) {
				sb = new StringBuilder();
				accumulator.put(key, sb);
			}
			if (e.getDelta() != null) sb.append(e.getDelta());

		} else if (event instanceof ThinkingBlockEndEvent) {
			ThinkingBlockEndEvent e = (ThinkingBlockEndEvent) event;
			String key = "thinking_" + e.getBlockId();
			StringBuilder sb = (StringBuilder) accumulator.remove(key);
			if (sb != null) {
				contentBlocks.add(ThinkingBlock.builder().thinking(sb.toString()).build());
			}

		// ── ToolUseBlock (tool call): Start → Delta* → End ──
		} else if (event instanceof ToolCallStartEvent) {
			ToolCallStartEvent e = (ToolCallStartEvent) event;
			Map<String, Object> entry = new HashMap<>();
			entry.put("name", e.getToolCallName());
			entry.put("content", new StringBuilder());
			accumulator.put("toolcall_" + e.getToolCallId(), entry);

		} else if (event instanceof ToolCallDeltaEvent) {
			ToolCallDeltaEvent e = (ToolCallDeltaEvent) event;
			String key = "toolcall_" + e.getToolCallId();
			@SuppressWarnings("unchecked")
			Map<String, Object> entry = (Map<String, Object>) accumulator.get(key);
			if (entry == null) {
				entry = new HashMap<>();
				entry.put("name", e.getToolCallName());
				entry.put("content", new StringBuilder());
				accumulator.put(key, entry);
			}
			if (e.getToolCallName() != null) entry.put("name", e.getToolCallName());
			StringBuilder sb = (StringBuilder) entry.get("content");
			if (e.getDelta() != null) sb.append(e.getDelta());

		} else if (event instanceof ToolCallEndEvent) {
			ToolCallEndEvent e = (ToolCallEndEvent) event;
			String key = "toolcall_" + e.getToolCallId();
			@SuppressWarnings("unchecked")
			Map<String, Object> entry = (Map<String, Object>) accumulator.remove(key);
			String name = e.getToolCallName();
			String content = "";
			if (entry != null) {
				if (name == null) name = (String) entry.get("name");
				StringBuilder sb = (StringBuilder) entry.get("content");
				if (sb != null) content = sb.toString();
			}
			// 尝试将累积的 content 解析为 JSON input
			Map<String, Object> input = Collections.emptyMap();
			if (content != null && !content.isEmpty()) {
				try {
					@SuppressWarnings("unchecked")
					Map<String, Object> parsed = JSONUtil.toBean(content, Map.class);
					if (parsed != null) input = parsed;
				} catch (Exception ignored) {
					// content 不是合法 JSON，保留为空 input
				}
			}
			contentBlocks.add(ToolUseBlock.builder()
					.id(e.getToolCallId())
					.name(name)
					.input(input)
					.content(content)
					.build());

		// ── ToolResultBlock: Start → (TextDelta | DataDelta)* → End ──
		} else if (event instanceof ToolResultStartEvent) {
			ToolResultStartEvent e = (ToolResultStartEvent) event;
			Map<String, Object> entry = new HashMap<>();
			entry.put("name", e.getToolCallName());
			entry.put("output", new ArrayList<ContentBlock>());
			accumulator.put("toolresult_" + e.getToolCallId(), entry);

		} else if (event instanceof ToolResultTextDeltaEvent) {
			ToolResultTextDeltaEvent e = (ToolResultTextDeltaEvent) event;
			String key = "toolresult_" + e.getToolCallId();
			@SuppressWarnings("unchecked")
			Map<String, Object> entry = (Map<String, Object>) accumulator.get(key);
			if (entry == null) {
				entry = new HashMap<>();
				entry.put("name", e.getToolCallName());
				entry.put("output", new ArrayList<ContentBlock>());
				accumulator.put(key, entry);
			}
			if (e.getToolCallName() != null) entry.put("name", e.getToolCallName());
			@SuppressWarnings("unchecked")
			List<ContentBlock> output = (List<ContentBlock>) entry.get("output");
			if (e.getDelta() != null) {
				output.add(TextBlock.builder().text(e.getDelta()).build());
			}

		} else if (event instanceof ToolResultDataDeltaEvent) {
			ToolResultDataDeltaEvent e = (ToolResultDataDeltaEvent) event;
			String key = "toolresult_" + e.getToolCallId();
			@SuppressWarnings("unchecked")
			Map<String, Object> entry = (Map<String, Object>) accumulator.get(key);
			if (entry == null) {
				entry = new HashMap<>();
				entry.put("name", e.getToolCallName());
				entry.put("output", new ArrayList<ContentBlock>());
				accumulator.put(key, entry);
			}
			if (e.getToolCallName() != null) entry.put("name", e.getToolCallName());
			@SuppressWarnings("unchecked")
			List<ContentBlock> output = (List<ContentBlock>) entry.get("output");
			if (e.getData() != null) {
				output.add(e.getData());
			}

		} else if (event instanceof ToolResultEndEvent) {
			ToolResultEndEvent e = (ToolResultEndEvent) event;
			String key = "toolresult_" + e.getToolCallId();
			@SuppressWarnings("unchecked")
			Map<String, Object> entry = (Map<String, Object>) accumulator.remove(key);
			String name = e.getToolCallName();
			List<ContentBlock> output = List.of();
			if (entry != null) {
				if (name == null) name = (String) entry.get("name");
				@SuppressWarnings("unchecked")
				List<ContentBlock> entryOutput = (List<ContentBlock>) entry.get("output");
				if (entryOutput != null) output = entryOutput;
			}
			contentBlocks.add(ToolResultBlock.builder()
					.id(e.getToolCallId())
					.name(name)
					.output(output)
					.state(e.getState())
					.build());

		// ── HintBlock: 一次性事件，直接写入 ──
		} else if (event instanceof HintBlockEvent) {
			HintBlockEvent e = (HintBlockEvent) event;
			contentBlocks.add(new HintBlock(e.getBlockId(), e.getHint(), e.getHintSource()));

		// ── AgentResultEvent: 兜底，若流式事件未产生任何 block 则从最终结果提取 ──
		} else if (event instanceof AgentResultEvent) {
			AgentResultEvent e = (AgentResultEvent) event;
			Msg result = e.getResult();
			if (result != null && result.getContent() != null && !result.getContent().isEmpty()) {
				if (contentBlocks.isEmpty()) {
					contentBlocks.addAll(result.getContent());
				}
			}
		}
		// 其他事件类型 (AgentStart/End, ModelCallStart/End, DataBlock*, 等) 不需要写入 contentBlocks
		
		
		
		/*
		 * RequireExternalExecutionEvent
		 * 
A
// 只注册 Schema，不提供实现
ToolSchema schema = ToolSchema.builder()
    .name("send_high_value_transfer")
    .description("高额转账，需要人工确认并在外部银行系统执行")
    .parameters(...) // JSON Schema
    .build();

toolkit.registerSchema(schema); // ← 注册为外部工具

B
@Tool(name = "call_external_api", description = "调用外部 API")
public ToolResultBlock callExternalApi(
        @ToolParam(name = "url") String url) {
    // 运行时判断需要外部处理，抛出异常暂停执行
    throw new ToolSuspendException("等待外部 API 响应: " + url);
}
		 */
	}
}
