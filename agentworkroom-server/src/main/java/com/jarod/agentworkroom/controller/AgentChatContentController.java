package com.jarod.agentworkroom.controller;


import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jarod.agentworkroom.annotation.ResponseRaw;
import com.jarod.agentworkroom.bean.agentscope.TypeContentBlock;
import com.jarod.agentworkroom.model.AgentChatContent;
import com.jarod.agentworkroom.service.AgentChatContentService;
import com.jarod.agentworkroom.service.agent.AgentChatManagerService;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.json.JSONUtil;
import co.elastic.clients.util.MapBuilder;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.event.AgentEndEvent;
import io.agentscope.core.event.AgentEvent;
import io.agentscope.core.event.AgentResultEvent;
import io.agentscope.core.event.CustomEvent;
import io.agentscope.core.message.ContentBlock;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.TextBlock;
import io.agentscope.core.message.UserMessage;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;

@Slf4j
@RestController
@RequestMapping("/api/agent-chat-content")
public class AgentChatContentController {

    @Autowired
    private AgentChatContentService agentChatContentService;
    
    @Autowired
    private AgentChatManagerService agentChatManagerService;

    /**
     * 新增智能体聊天内容
     */
    @PostMapping
    public Object add(@RequestBody AgentChatContent agentChatContent) {
        return agentChatContentService.add(agentChatContent);
    }

    /**
     * 根据ID删除智能体聊天内容
     */
    @DeleteMapping("/{id}")
    public Object delete(@PathVariable Long id) {
        agentChatContentService.deleteById(id);
        return null;
    }

    /**
     * 根据ID查询智能体聊天内容
     */
    @GetMapping("/{id}")
    public Object findById(@PathVariable Long id) {
        return agentChatContentService.findById(id);
    }

    /**
     * 根据智能体聊天ID查询所有聊天内容
     */
    @GetMapping("/by-chat/{agentChatId}")
    public Object findByAgentChatId(@PathVariable Long agentChatId) {
        return agentChatContentService.findAllByAgentChatId(agentChatId);
    }
    /**
     * 根据智能体聊天内容ID查询聊天内容
     */
    @GetMapping("/by-chat-answer/{agentChatContentId}")
    public Object findByAnswerAgentChatContentId(@PathVariable Long agentChatContentId) {
        return agentChatContentService.findByAnswerAgentChatContentId(agentChatContentId);
    }
    
    /**
     * 获取AgentChatContent的智能体响应
     * 
     * @param id AgentChatContent id
     * @return sse流式输出
     */
    @ResponseRaw
    @RequestMapping("/reply/{id}")
    public Object reply(@PathVariable Long id) {
    	AgentChatContent content=this.agentChatContentService.findById(id);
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
    		            List<TypeContentBlock> list=finalMsg.getContent()==null?Collections.EMPTY_LIST:finalMsg.getContent().stream().map(el->new TypeContentBlock(el)).collect(Collectors.toList());
    		            agentChatContentService.reply(content, JSONUtil.toJsonPrettyStr(list) , text);
    		        }
    		   }).doOnError(error -> {
    			   String text="出错了："+error.getLocalizedMessage();
    			   log.error("doOnError： "+text);
    			   List<ContentBlock> contentBlock=ListUtil.toList(TextBlock.builder().text(text).build());
    			   agentChatContentService.reply(content, JSONUtil.toJsonPrettyStr(contentBlock), text);
    		   }).onErrorResume(error-> {
    			   log.error("onErrorResume",error);
    			   return Flux.just();
    		   });
    }
}
