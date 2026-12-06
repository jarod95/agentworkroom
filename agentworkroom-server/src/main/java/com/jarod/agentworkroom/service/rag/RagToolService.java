package com.jarod.agentworkroom.service.rag;

import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jarod.agentworkroom.service.agent.AgentContext;

import io.agentscope.core.tool.Tool;
import io.agentscope.core.tool.ToolParam;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RagToolService {
	@Autowired
	private RagService ragService;
	
	@Tool(
            name = "kownledge_search",
            description = "根据关键词搜索知识库。输入搜索关键词，返回匹配的结果摘要列表，包含引用文件的页数和行数。当用户需要通过关键字查找知识库时使用此工具。"
        )
    public String kownledge_search(
    		@ToolParam(name = "keyword", description = "搜索关键词，例如 '某某规格' 或 '某某流程'") String keyword,
    		AgentContext agentContext
    		) {
		Set<Long> kownledgeIds=agentContext.getKownledgeIds();
		if (kownledgeIds!=null && kownledgeIds.size()>0) {
			StringBuffer allResult=new StringBuffer();
			kownledgeIds.forEach(el-> {
				try {
					String result=ragService.search(el, keyword);
					allResult.append(result);
					allResult.append("\n--------------------------------------\n");
				} catch(Throwable t) {
					log.error("kownledge search error: "+el,t);
					allResult.append("搜素出错：");
					allResult.append(t.getLocalizedMessage());
					allResult.append("\n--------------------------------------\n");
				}
			});
			return allResult.toString();
		} else {
			return "没有找到任何内容";
		}
		
	}
}
