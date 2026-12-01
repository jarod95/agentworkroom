package com.jarod.agentworkroom.bean.agentscope;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import cn.hutool.json.JSONUtil;
import io.agentscope.core.message.ContentBlock;
import io.agentscope.core.message.ToolCallState;
import io.agentscope.core.message.ToolResultBlock;
import io.agentscope.core.message.ToolUseBlock;

public class TypeContentBlockUtils {
	public static List<TypeContentBlock> convert(List<? extends ContentBlock> list) {
		if (list==null || list.size()==0) {
			return Collections.EMPTY_LIST;
		} else {
			List<TypeContentBlock> typeList=list.stream().map(el-> {
				if (el instanceof ToolResultBlock) {
					ToolResultBlock tl=(ToolResultBlock)el;
					List<TypeContentBlock> tlist=convert(tl.getOutput());
					TypeToolResultBlock typeEl=new TypeToolResultBlock(
							tl.getId(), tl.getName(), tlist, tl.getMetadata(),
							tl.getState()
							);
					return new TypeContentBlock(typeEl);
				} else {
					return new TypeContentBlock(el);
				}
			}).collect(Collectors.toList());
			return typeList;
		}
	}
	
	/**
	 * 将 Map 转换为 ToolUseBlock
	 * 适用于从 JSON 反序列化后的 Map、前端回传的确认参数等场景
	 */
	public static ToolUseBlock mapToToolUseBlock(Object map) {
		if (map instanceof Map) {
			return mapToToolUseBlock((Map)map);
		} else {
			return mapToToolUseBlock(JSONUtil.toBean(JSONUtil.toJsonStr(map), Map.class));
		}
	}
	public static ToolUseBlock mapToToolUseBlock(Map map) {
	    if (map == null) {
	        throw new IllegalArgumentException("Map cannot be null");
	    }

	    String id = (String) map.get("id");
	    String name = (String) map.get("name");

	    // input 是工具调用的参数 Map，对应 LLM 输出的 arguments
	    @SuppressWarnings("unchecked")
	    Map<String, Object> input = (Map<String, Object>) map.get("input");

	    if (id == null || name == null) {
	        throw new IllegalArgumentException(
	            "ToolUseBlock requires 'id' and 'name', got: " + map.keySet());
	    }
	    
	    String content=(String)map.get("content");
	    Map metadata=(Map) map.get("metadata");
	    String state=(String)map.get("state");
	    
	    return ToolUseBlock.builder()
	        .id(id)
	        .name(name)
	        .input(input != null ? input : Collections.EMPTY_MAP)
	        .content(content == null ? "" : content)
	        .metadata(metadata != null ? metadata : Collections.EMPTY_MAP)
	        .state(state == null ? null : stateFromString(state))
	        .build();
	}
	
	public static ToolCallState stateFromString(String stateStr) {
		ToolCallState state=null;
		switch (stateStr.toUpperCase()) {
		case "PENDING":
			state=ToolCallState.PENDING;
			break;
		case "ASKING":
			state=ToolCallState.ASKING;
			break;
		case "ALLOWED":
			state=ToolCallState.ALLOWED;
			break;
		case "SUBMITTED":
			state=ToolCallState.SUBMITTED;
			break;
		case "FINISHED":
			state=ToolCallState.FINISHED;
			break;
		}
		return state;
	}
}
