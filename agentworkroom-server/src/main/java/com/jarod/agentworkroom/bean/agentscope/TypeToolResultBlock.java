package com.jarod.agentworkroom.bean.agentscope;

import java.util.List;
import java.util.Map;

import io.agentscope.core.message.ToolResultState;
import lombok.Data;

@Data
public final class TypeToolResultBlock {
	private String id;
    private String name;
    private List<TypeContentBlock> output;
    private Map<String, Object> metadata;
    private ToolResultState state;
    public TypeToolResultBlock() {
    	super();
    }
	public TypeToolResultBlock(String id, String name, List<TypeContentBlock> output, Map<String, Object> metadata,
			ToolResultState state) {
		super();
		this.id = id;
		this.name = name;
		this.output = output;
		this.metadata = metadata;
		this.state = state;
	}
    
}