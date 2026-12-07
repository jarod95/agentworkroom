package com.jarod.agentworkroom.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import com.jarod.agentworkroom.bean.agentscope.TypeContentBlock;
import com.jarod.agentworkroom.bean.agentscope.TypeContentBlockUtils;
import com.jarod.agentworkroom.model.AgentChatContent;
import com.jarod.agentworkroom.repository.AgentChatContentRepository;
import com.jarod.agentworkroom.service.agent.AgentChatManagerService;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.json.JSONUtil;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.event.AgentEvent;
import io.agentscope.core.event.AgentResultEvent;
import io.agentscope.core.message.ContentBlock;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.TextBlock;
import io.agentscope.core.message.UserMessage;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;

@Slf4j
@Service
public class AgentChatContentService {

    @Autowired
    private AgentChatContentRepository agentChatContentRepository;
    
    @Autowired
    private AgentChatManagerService agentChatManagerService;

    /**
     * 新增智能体聊天内容
     */
    @Transactional(rollbackOn=Throwable.class)
    public AgentChatContent add(AgentChatContent agentChatContent) {
    	agentChatContent.setRole(AgentChatContent.ROLE_USER);
    	agentChatContent.setCreatedAt(LocalDateTime.now());
    	agentChatContent.setUserId("0");
        return agentChatContentRepository.save(agentChatContent);
    }

    /**
     * 根据ID删除智能体聊天内容
     */
    @Transactional(rollbackOn=Throwable.class)
    public void deleteById(Long id) {
        agentChatContentRepository.deleteById(id);
    }
    
    /**
     * 根据AgentChatID删除智能体聊天内容
     */
    @Transactional(rollbackOn=Throwable.class)
    public void deleteByAgentChatId(Long agentChatId) {
    	List<AgentChatContent> list=this.findAllByAgentChatId(agentChatId);
        agentChatContentRepository.deleteAll(list);
    }

    /**
     * 根据ID查询智能体聊天内容
     */
    public AgentChatContent findById(Long id) {
        return agentChatContentRepository.findById(id).orElse(null);
    }


    /**
     * 根据智能体聊天ID查询所有聊天内容
     */
    public List<AgentChatContent> findAllByAgentChatId(Long agentChatId) {
        return agentChatContentRepository.findAllByAgentChatId(agentChatId);
    }

    /**
     * 根据智能体聊天内容ID查询聊天内容
     */
    public AgentChatContent findByAnswerAgentChatContentId(Long agentChatContentId) {
        return agentChatContentRepository.findByAnswerAgentChatContentId(agentChatContentId);
    }
    
    public Flux<AgentEvent> reply(Long id) {
    	AgentChatContent content=findById(id);
    	ReActAgent agent=agentChatManagerService.getAgent(content.getAgentChatId());
    	log.info("reply for: "+content.getTextContent());
    	return agent.streamEvents(new UserMessage(content.getUserId(), content.getTextContent()))
    			.doOnNext(event -> {
    		        if (event instanceof AgentResultEvent resultEvent) {
    		            // 获取最终结果消息
    		            Msg finalMsg = resultEvent.getResult();
    		            String text = finalMsg.getTextContent();
    		            // 可在此处将结果写入数据库
    		            log.info(id+" save reply message: ");
    		            log.info(text);
    		            List<TypeContentBlock> list=TypeContentBlockUtils.convert(finalMsg.getContent());
    		            reply(content, JSONUtil.toJsonPrettyStr(list) , text);
    		        }
    		   }).doOnError(error -> {
    			   String text="出错了："+error.getLocalizedMessage();
    			   log.error("doOnError： "+text);
    			   List<ContentBlock> contentBlock=ListUtil.toList(TextBlock.builder().text(text).build());
    			   reply(content, JSONUtil.toJsonPrettyStr(contentBlock), text);
    		   }).onErrorResume(error-> {
    			   log.error("onErrorResume",error);
    			   return Flux.just();
    		   });
    }
    
    public void reply(Long id, String content, String text) {
    	AgentChatContent agentChatContent=this.findById(id);
    	this.reply(agentChatContent, content, text);
    }
    public void reply(AgentChatContent chatContent, String content, String text) {
    	AgentChatContent reply=new AgentChatContent();
    	reply.setAgentChatId(chatContent.getAgentChatId());
    	reply.setAnswerAgentChatContentId(chatContent.getId());
    	reply.setContent(content);
    	reply.setTextContent(text);
    	reply.setCreatedAt(LocalDateTime.now());
    	reply.setRole(AgentChatContent.ROLE_ASSISTANT);
    	reply.setUserId(chatContent.getUserId());
    	agentChatContentRepository.save(reply);
    	
    }
}
