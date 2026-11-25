package com.jarod.agentworkroom;

import io.agentscope.core.message.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.jarod.agentworkroom.bean.agentscope.TypeContentBlock;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.json.JSONUtil;

public class ContentBlockListJson {
	public static void main(String[] args) {
		// ⚠️ 重要提示：AgentScope V2 对 Msg 实行强类型校验，
		// 不同 role 允许的 ContentBlock 不同，非法组合在构造期直接抛异常。
		// 以下 List 仅演示"如何创建每种 Block"，不能全部放入同一条 Msg。

		List<ContentBlock> allContentBlocks = List.of(

		    // 1. TextBlock —— 纯文本（USER / ASSISTANT / SYSTEM 均可）
		    TextBlock.builder()
		        .text("这是一段普通文本回复")
		        .build(),

		    // 2. ThinkingBlock —— 模型思考链（仅 ASSISTANT）
		    ThinkingBlock.builder()
		        .thinking("用户请求分析销售数据，需要先查询数据库再生成图表...")
		        .metadata(Collections.EMPTY_MAP)
		        .build(),

		    // 3. ToolUseBlock —— 工具调用请求（仅 ASSISTANT）
		    ToolUseBlock.builder()
		        .id("toolu_001")
		        .name("execute_sql")
		        .content("content ...")
		        .metadata(Collections.EMPTY_MAP)
		        .input(Map.of(
		            "sql", "SELECT * FROM sales WHERE quarter='Q3'",
		            "database", "analytics_prod"
		        ))
		        .state(ToolCallState.ALLOWED)
		        .build(),

		    // 4. ToolResultBlock —— 工具执行结果（仅 TOOL 角色消息）
		    new ToolUseBlock(
		    		"id","name",Collections.EMPTY_MAP,"",Collections.EMPTY_MAP,ToolCallState.ALLOWED
		    		),

		    // 5. ImageBlock —— 图片（USER / ASSISTANT，部分文档列出）
		    ImageBlock.builder()
		        .source(URLSource.builder().url("https://example.com/chart.png").build())
		        .maxPixels(1024)
		        .minPixels(600)
		        .build(),

		    // 6. DataBlock —— 文件/二进制数据（USER / ASSISTANT，部分文档列出）
		    DataBlock.builder()
		    	.id("d")
		    	 .name("tt.csv")
		        .source((URLSource.builder().url("https://example.com/chart.png").build()))
		        .build(),

		    // 7. AudioBlock —— 音频（部分文档列出，USER / ASSISTANT）
		     AudioBlock.builder()
		     	.source((URLSource.builder().url("https://example.com/chart.png").build()))
		         .build(),

		    // 8. VideoBlock —— 视频（部分文档列出，USER / ASSISTANT）
		     VideoBlock.builder()
		         .source((URLSource.builder().url("https://example.com/chart.png").build()))
		         .build(),

		     //9. HintBlock —— 给用户的提示注入（部分文档列出，ASSISTANT）
		     new HintBlock("001","hit","source")
		);
		
		
		System.out.println(JSONUtil.toJsonPrettyStr(
				allContentBlocks.stream().map(el->new TypeContentBlock(el)).collect(Collectors.toList())
				));
	}
}
