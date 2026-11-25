package com.jarod.agentworkroom.bean.agentscope;

import io.agentscope.core.message.ContentBlock;
import lombok.Data;

@Data
public class TypeContentBlock {
	private String type;
	private ContentBlock data;
	public TypeContentBlock() {
		
	}
	public TypeContentBlock(ContentBlock data) {
		this(data==null?null:data.getClass().getSimpleName(),data);
	}
	public TypeContentBlock(String type, ContentBlock data) {
		super();
		this.type = type;
		this.data = data;
	}
}