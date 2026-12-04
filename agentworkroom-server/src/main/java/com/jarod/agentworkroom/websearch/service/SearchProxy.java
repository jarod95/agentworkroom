package com.jarod.agentworkroom.websearch.service;

import com.jarod.agentworkroom.websearch.provider.SearchProvider;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.FileNameUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.URLUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import io.agentscope.core.tool.Tool;
import io.agentscope.core.tool.ToolParam;

import com.jarod.agentworkroom.config.WebSearchProperties;
import com.jarod.agentworkroom.service.agent.AgentContext;
import com.jarod.agentworkroom.utils.JSoupUtils;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;

@Slf4j
@Service
public class SearchProxy {
    private final List<SearchProvider> providers;
    private final WebSearchProperties properties;
    private final SearchAggregator aggregator;
    private final ProviderRateLimiter rateLimiter;
    private final ExecutorService executor;

    public SearchProxy(List<SearchProvider> providers,
    		WebSearchProperties properties,
                       SearchAggregator aggregator,
                       ProviderRateLimiter rateLimiter) {
        this.providers = providers;
        this.properties = properties;
        this.aggregator = aggregator;
        this.rateLimiter = rateLimiter;
        this.executor = Executors.newFixedThreadPool(Math.max(2, properties.getParallelism()));
    }

    
    @Tool(
            name = "web_download",
            description = "读取指定URL的文本内容并返回正文。适用于获取网页文章、文档页面等可读内容。当用户提供URL且需要提取其中的文字信息时使用此工具，不要用于下载文件。"
        )
    public String web_download(
        @ToolParam(name = "url", description = "要读取的完整URL地址，例如 'https://example.com/article'") String url,
        AgentContext agentContext
    ) {
    	try {
	    	String name=FileNameUtil.getName(URLUtil.getPath(url));
	    	if (StringUtils.isBlank(name)) {
	    		name=System.currentTimeMillis()+"_"+RandomUtil.randomInt(100000, 999999);
	    	}
	    	String path="/download/"+DateUtil.format(LocalDateTime.now(),"yyyy-MM-dd")+"/"+name;
	    	
	    	File file=new File(agentContext.getWorkroomPath(),path);
	    	FileUtil.mkParentDirs(file);
	    	HttpUtil.downloadFile(url, file);
	        return "下载成功，路径："+path;
    	} catch(Throwable t) {
    		log.error("web_download error",t);
    		return "下载失败："+t.getLocalizedMessage();
    	}
    }
    
    @Tool(
            name = "web_get",
            description = "读取指定URL的文本内容并返回正文。适用于获取网页文章、文档页面等可读内容。当用户提供URL且需要提取其中的文字信息时使用此工具，不要用于下载文件。"
        )
    public String web_get(
    		@ToolParam(name = "url", description = "要读取的完整URL地址，例如 'https://example.com/article'") String url
    		) {
    	try {
    		System.out.println("web_get: "+url);
	    	String html=HttpUtil.get(url);
	    	String markdown=JSoupUtils.parseHtml2Markdown(html);
	    	String text=StringUtils.isBlank(markdown)?"返回内容为空！":markdown;
	    	System.out.println("result: "+text);
	    	return text;
    	} catch(Throwable t) {
    		log.error("web_get error",t);
    		return "读取失败："+t.getLocalizedMessage();
    	}
    }
    
    @Tool(
            name = "web_search",
            description = "根据关键词搜索信息。输入搜索关键词，返回匹配的结果摘要列表。当用户需要通过关键字查找内容而非指定URL时使用此工具。"
        )
    public String web_search(
    		@ToolParam(name = "keyword", description = "搜索关键词，例如 'MES规格' 或 '最新的Skill排名'") String keyword
    		) {
    	try {
    		System.out.println("web_search: "+keyword);
    		SearchResponse response=this.search(keyword, 50, null);
    		List<SearchResult> results=response.results();
    		if (results.size()==0) {
        		System.out.println("result: 空");
    			return "未找到任何内容";
    		} else {
    			StringBuffer buffer=new StringBuffer();
    			for (SearchResult result:results) {
    				buffer.append("* ");
    				buffer.append(result.title());
    				buffer.append("\n");
    				buffer.append("url: ");
    				buffer.append(result.url());
    				buffer.append("\n");
    				buffer.append("source: ");
    				buffer.append(result.source());
    				buffer.append("\n");
    				buffer.append("score: ");
    				buffer.append(result.score());
    				buffer.append("\n\n");
    			}
    			String text=buffer.toString();
        		System.out.println("result: "+text);
    			return text;
    		}
    	} catch(Throwable t) {
    		log.error("web_get error",t);
    		return "读取失败："+t.getLocalizedMessage();
    	}
    }
    
    
    /** web搜素 */
    public SearchResponse search(
    		@ToolParam(name = "key", description = "关键字") String key
    		) {
    	return this.search(key, 500, null);
    }
    /** web搜素 */
    public SearchResponse search(String query, int limit, List<String> requestedProviders) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        Set<String> selected = requestedProviders == null || requestedProviders.isEmpty()
                ? Set.of() : new HashSet<>(requestedProviders);
        List<SearchProvider> targets = providers.stream()
                .filter(p -> isEnabled(p.name()))
                .filter(p -> selected.isEmpty() || selected.contains(p.name()))
                .toList();

        Map<String, String> errors = new ConcurrentHashMap<>();
        List<CompletableFuture<List<SearchResult>>> tasks = new ArrayList<>();
        for (SearchProvider provider : targets) {
            long delay = rateLimiter.reserveDelayMillis(provider.name());
            CompletableFuture<List<SearchResult>> task = new CompletableFuture<>();
            tasks.add(task);
            if (delay > properties.getMaxWaitMs()) {
                errors.put(provider.name(), "Rate limited: next slot is in " + delay + " ms");
                task.complete(List.of());
                continue;
            }
            task.orTimeout(properties.getTimeoutMs() + delay + properties.getMaxWaitMs() + 1000L,
                    TimeUnit.MILLISECONDS).exceptionally(ex -> {
                errors.put(provider.name(), conciseError(ex));
                return List.of();
            });
            scheduleProvider(provider, query, safeLimit, task, errors, delay);
        }

        List<SearchResult> all = tasks.stream()
                .map(task -> task.exceptionally(ex -> List.of()).join())
                .flatMap(Collection::stream)
                .toList();
        List<SearchResult> merged = aggregator.aggregate(all, safeLimit);
        return new SearchResponse(query, merged.size(), merged, errors, Instant.now());
    }

    private void scheduleProvider(SearchProvider provider, String query, int limit,
                                  CompletableFuture<List<SearchResult>> task,
                                  Map<String, String> errors, long delayMs) {
        CompletableFuture.delayedExecutor(delayMs, TimeUnit.MILLISECONDS, executor).execute(() -> {
            if (task.isDone()) return;
            // 不在工作线程中阻塞等待并发许可；繁忙时短暂延后重试。
            if (!rateLimiter.tryAcquire(provider.name())) {
                scheduleProvider(provider, query, limit, task, errors, 250);
                return;
            }
            try {
                List<SearchResult> result = provider.search(query, limit);
                task.complete(result);
            } catch (com.jarod.agentworkroom.websearch.provider.ProviderAccessException e) {
                rateLimiter.onFailure(provider.name(), e);
                errors.put(provider.name(), conciseError(e));
                task.complete(List.of());
            } catch (Exception e) {
                errors.put(provider.name(), conciseError(e));
                task.complete(List.of());
            } finally {
                rateLimiter.release(provider.name());
            }
        });
    }

    private boolean isEnabled(String name) {
        var p = properties.getProviders();
        return switch (name) {
            case "bing" -> p.getBing().isEnabled();
            case "baidu" -> p.getBaidu().isEnabled();
            case "so360" -> p.getSo360().isEnabled();
            case "duckduckgo" -> p.getDuckduckgo().isEnabled();
            default -> false;
        };
    }

    @PreDestroy
    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(3, TimeUnit.SECONDS)) executor.shutdownNow();
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private String conciseError(Throwable e) {
        Throwable cause = e;
        while (cause.getCause() != null) cause = cause.getCause();
        String message = cause.getMessage();
        return cause.getClass().getSimpleName() + (message == null ? "" : ": " + message);
    }
}
