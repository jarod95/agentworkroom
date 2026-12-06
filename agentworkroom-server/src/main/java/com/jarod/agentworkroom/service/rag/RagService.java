package com.jarod.agentworkroom.service.rag;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.example.rag.config.Option;
import com.example.rag.model.Citation;
import com.example.rag.model.SearchResponse;
import com.example.rag.service.AdvancedRagService;

@Service
public class RagService {
	private Map<Long,AdvancedRagService> ragServiceMap=new HashMap<>();
	public AdvancedRagService getRagService(Long id) {
		return ragServiceMap.get(id);
	}
	public void remove(Long id) throws Exception {
		AdvancedRagService ragService=ragServiceMap.remove(id);
		ragService.close();
	}
	public void create(Long id,String path) throws Exception {
		Path pathPath=Path.of(path);
		Path indexPath=pathPath.resolve("./rag-index");
		Option option=Option.builder(indexPath.toAbsolutePath().toString())
	            .chunkMaxChars(1800).chunkOverlapLines(3).finalTopK(10)
	            .bm25(1.5f,.75f).exactPhraseBoost(true)
	            .build();
		AdvancedRagService ragService=new AdvancedRagService(option);
		ragService.importDirectory(pathPath);
		ragServiceMap.put(id, ragService);
	}
	public String search(Long id, String query) throws Exception {
		AdvancedRagService ragService=ragServiceMap.get(id);
		SearchResponse response=ragService.search(query);
		StringBuffer result=new StringBuffer();
		for (Citation citation:response.results()) {
			result.append("# 文档标题：");result.append(citation.documentTitle());result.append("\n");
			result.append("文档页数：");result.append(citation.pageStart());result.append("-");result.append(citation.pageEnd());result.append("\n");
			result.append("文档行数：");result.append(citation.lineStart());result.append("-");result.append(citation.lineEnd());result.append("\n");
			result.append("匹配内容：");result.append(citation.quotedText());result.append("\n");
			result.append("\n");
		}
		return result.toString();
	}
}