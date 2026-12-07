package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import com.jarod.agentworkroom.model.Channel;
import com.jarod.agentworkroom.model.Knowledge;
import com.jarod.agentworkroom.model.Llm;
import com.jarod.agentworkroom.service.agent.channel.xmpp.XMPPChannelService;
import com.jarod.agentworkroom.service.rag.RagService;

import lombok.extern.slf4j.Slf4j;

/**
 * 初始化服务
 *
 * 服务启动后检查大模型供应商表是否有数据，
 * 如果没有数据，则初始化默认的供应商列表。
 */
@Slf4j
@Service
public class InitService implements ApplicationRunner {

    @Autowired
    private LlmService llmService;
    @Autowired
    private ChannelService channelService;
    @Autowired
    private ChannelProviderService channelProviderService;
    @Autowired
    private KnowledgeService knowledgeService;
    @Autowired
    private RagService ragService;
    @Autowired
	private ScheduledTaskService scheduledTaskService;
    @Autowired
    private XMPPChannelService xmppChannelService;
    
    @Override
    @Transactional(rollbackOn=Throwable.class)
    public void run(ApplicationArguments args) {
        List<Llm> llmList = llmService.findAll();
        if (llmList == null || llmList.isEmpty()) {
        	
            log.info("大模型供应商数据为空，开始初始化默认供应商数据...");

            // Ollama
            llmService.add(new Llm("Ollama", "ollama", "http://localhost:11434"));

            // OpenAI
            llmService.add(new Llm("OpenAI", "openai", "https://api.openai.com/v1"));

            // 智谱GLM
            llmService.add(new Llm("智谱GLM", "openai", "https://open.bigmodel.cn/api/paas/v4"));

            // 月之暗面Kimi
            llmService.add(new Llm("月之暗面Kimi", "openai", "https://api.moonshot.cn/v1"));

            // MiniMax
            llmService.add(new Llm("MiniMax", "openai", "https://api.minimaxi.com/v1"));

            // 阿里云DashScope
            llmService.add(new Llm("阿里云DashScope", "dashscope", "https://dashscope.aliyuncs.com/compatible-mode/v1"));

            // 谷歌Gemini
            llmService.add(new Llm("谷歌Gemini", "gemini", "https://generativelanguage.googleapis.com/v1beta"));

            // Anthropic Claude
            llmService.add(new Llm("Anthropic Claude", "anthropic", "https://api.anthropic.com/v1"));

            // DeepSeek
            llmService.add(new Llm("DeepSeek", "openai", "https://api.deepseek.com/v1"));

            log.info("默认大模型供应商数据初始化完成，共初始化 9 条数据");
        } else {
        	log.info("大模型供应商数据已存在，跳过初始化，当前数量: {}", llmList.size());
        }
        
        List<Channel> channelList=channelService.findAll();
        if (channelList == null || channelList.isEmpty()) {
        	
            log.info("channel数据为空，开始初始化默认channel数据...");

            // xmpp
            channelService.add(new Channel("开放即时通讯协议", "XMPP", "‌XMPP（可扩展消息与存在协议）是一种基于 XML 的开放式即时通讯协议‌，前身是 Jabber，后经 IETF 标准化为 RFC 3920。它主要用于实时消息、在线状态（Presence）和联系人列表管理，核心特点是开放、去中心化、可扩展性强。‌‌\r\n免费服务： https://xmpp.cc/"));

            log.info("默认channel数据初始化完成，共初始化 1 条数据");
        } else {
        	log.info("channel数据已存在，跳过初始化，当前数量: {}", channelList.size());
        	channelProviderService.findAll().forEach(el->{
        		if (el.isEnabled()) {
        			try {
						xmppChannelService.start(el);
					} catch (Throwable t) {
						log.error("xmpp channel start error",t);
					}
        		}
        	});
        }
        
        scheduledTaskService.initSchedules();
        
        List<Knowledge> knowledgeList = knowledgeService.findAll();
        if (knowledgeList!=null && knowledgeList.size()>0) {
        	knowledgeList.forEach(el -> {
        		ragService.create(el.getId(), el.getFilePath());
        	});
        }
    }
}
