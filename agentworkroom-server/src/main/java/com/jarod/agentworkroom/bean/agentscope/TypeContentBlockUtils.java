package com.jarod.agentworkroom.bean.agentscope;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import io.agentscope.core.message.ContentBlock;
import io.agentscope.core.message.ToolResultBlock;

public class TypeContentBlockUtils {
	public static List<TypeContentBlock> convert(List<ContentBlock> list) {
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
}
