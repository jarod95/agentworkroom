package com.jarod.agentworkroom.bean.agentscope;

import lombok.Data;

@Data
public class TypeContentBlock  {
	private String type;
	private Object data;
	public TypeContentBlock() {
		
	}
	public TypeContentBlock(Object data) {
		this(data==null?null:data.getClass().getSimpleName().replace("Block", ""),data);
	}
	public TypeContentBlock(String type, Object data) {
		super();
		this.type = type;
		this.data = data;
	}
}