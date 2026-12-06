package com.jarod.agentworkroom.service.rag;

import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.example.rag.config.Option;
import com.example.rag.model.Citation;
import com.example.rag.model.SearchResponse;
import com.example.rag.service.AdvancedRagService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RagService {
	private Map<Long,AdvancedRagService> ragServiceMap=new ConcurrentHashMap<>();
	public AdvancedRagService getRagService(Long id) {
		return ragServiceMap.get(id);
	}

	/**
	 * 异步移除并关闭指定ID的RAG服务
	 */
	@Async
	public void remove(Long id) {
		remove_(id);
	}
	private void remove_(Long id) {
		AdvancedRagService ragService=ragServiceMap.remove(id);
		if (ragService == null) {
			return;
		}
		log.info("remove kownledge: "+id);
		try {
			ragService.close();
		} catch (Throwable e) {
			log.error("关闭RAG服务失败, id={}", id, e);
		}
	}

	/**
	 * 异步创建并导入指定ID的RAG服务
	 */
	@Async
	public void create(Long id,String path) {
		log.info("kownledge create: "+path);
		this.remove_(id);
		try {
			Path pathPath=Path.of(path);
			Path indexPath=pathPath.resolve("./rag-index");
			Option option=Option.builder(indexPath.toAbsolutePath().toString())
		            .chunkMaxChars(1800).chunkOverlapLines(3).finalTopK(10)
		            .bm25(1.5f,.75f).exactPhraseBoost(true)
		            .build();
			AdvancedRagService ragService=new AdvancedRagService(option);
			ragService.importDirectory(pathPath);
			ragServiceMap.put(id, ragService);
			log.info("kownledge imported: "+path);
		} catch (Exception e) {
			log.error("创建RAG服务失败, id={}, path={}", id, path, e);
		}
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