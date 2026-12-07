package com.jarod.agentworkroom.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import com.jarod.agentworkroom.bean.agentscope.TypeContentBlock;
import com.jarod.agentworkroom.bean.agentscope.TypeContentBlockUtils;
import com.jarod.agentworkroom.model.AgentChatContent;
import com.jarod.agentworkroom.model.WorkChatContent;
import com.jarod.agentworkroom.repository.WorkChatContentRepository;
import com.jarod.agentworkroom.service.agent.AgentContext;
import com.jarod.agentworkroom.service.agent.AgentScopeService;
import com.jarod.agentworkroom.service.agent.WorkChatManagerService;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.json.JSONUtil;
import io.agentscope.core.agent.RuntimeContext;
import io.agentscope.core.event.AgentEvent;
import io.agentscope.core.event.AgentResultEvent;
import io.agentscope.core.event.ConfirmResult;
import io.agentscope.core.event.RequireUserConfirmEvent;
import io.agentscope.core.message.ContentBlock;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.TextBlock;
import io.agentscope.core.message.ToolCallState;
import io.agentscope.core.message.ToolUseBlock;
import io.agentscope.core.message.UserMessage;
import io.agentscope.harness.agent.HarnessAgent;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;

@Slf4j
@Service
public class WorkChatContentService {
    @Autowired
    private WorkChatContentRepository workChatContentRepository;
    @Autowired
    private WorkChatManagerService workChatManagerService;
    @Autowired
    private AgentScopeService agentScopeService;

    /**
     * 新增工作聊天内容
     */
    @Transactional(rollbackOn=Throwable.class)
    public WorkChatContent addUser(WorkChatContent workChatContent) {
    	workChatContent.setRole(AgentChatContent.ROLE_USER);
    	workChatContent.setCreatedAt(LocalDateTime.now());
    	workChatContent.setUserId("default");
        return workChatContentRepository.save(workChatContent);
    }
    @Transactional(rollbackOn=Throwable.class)
    public WorkChatContent add(WorkChatContent workChatContent) {
        return workChatContentRepository.save(workChatContent);
    }

    /**
     * 根据ID删除工作聊天内容
     */
    @Transactional(rollbackOn=Throwable.class)
    public void deleteById(Long id) {
        workChatContentRepository.deleteById(id);
    }

    /**
     * 根据WorkChatID删除工作聊天内容
     */
    @Transactional(rollbackOn=Throwable.class)
    public void deleteByWorkChatId(Long workChatId) {
    	List<WorkChatContent> list=this.findByWorkChatId(workChatId);
        workChatContentRepository.deleteAll(list);
    }

    /**
     * 根据ID查询工作聊天内容
     */
    public WorkChatContent findById(Long id) {
        return workChatContentRepository.findById(id).orElse(null);
    }

    /**
     * 根据工作聊天ID查询所有聊天内容
     */
    public List<WorkChatContent> findByWorkChatId(Long workChatId) {
        return workChatContentRepository.findByWorkChatId(workChatId);
    }

    /**
     * 根据回复的工作聊天内容ID查询聊天内容
     */
    public List<WorkChatContent> findByAnswerWorkChatContentId(Long answerWorkChatContentId) {
        return workChatContentRepository.findByAnswerWorkChatContentId(answerWorkChatContentId);
    }    
    
    public Flux<AgentEvent> reply(Long id) {
    	WorkChatContent content=findById(id);
    	return reply(content);
    }
    public Flux<AgentEvent> reply(WorkChatContent content) {
    	UserMessage userMessage=new UserMessage(content.getUserId(), content.getTextContent());
    	return reply(content,userMessage);
    }
    public Flux<AgentEvent> reply(WorkChatContent content, UserMessage userMessage) {
    	boolean isApprove=Boolean.TRUE.equals(content.getApproveNeed());
    	HarnessAgent agent=workChatManagerService.getAgent(content.getWorkChatId());
    	log.info((isApprove?"confirm":"reply")+" for "+content.getId()+": "+userMessage.getTextContent());
    	RuntimeContext context=workChatManagerService.buildRuntimeContext(content);
    	AgentContext agentContext=workChatManagerService.buildAgentContext(content);
    	context.put(AgentContext.class, agentContext);
    	
    	List<ContentBlock> contentBlocks=new ArrayList<>();
    	Map<String, Object> accumulator=new HashMap<>();
    	return agent.streamEvents(userMessage, context)
    			.doOnNext(event -> {
    				agentScopeService.addContentBlock(contentBlocks, accumulator, event);
    				if (event instanceof RequireUserConfirmEvent requireUserConfirmEvent) {
    					log.info("need user confirm");
    					context.put("_approveNeed", Boolean.TRUE);
    				} else if (event instanceof AgentResultEvent resultEvent) {
    		            // 获取最终结果消息
    		            Msg finalMsg = resultEvent.getResult();
    		            String text = finalMsg.getTextContent();
    		            // 有plan使用plan内容
    		            	ToolUseBlock planWriteToolUse=(ToolUseBlock)contentBlocks.stream().filter(el-> {
    		            		if (el instanceof ToolUseBlock toolUseBlock) {
    		            			return "plan_write".equals(toolUseBlock.getName());
    		            		} else {
    		            			return false;
    		            		}
    		            	}).findAny().orElse(null);
    		            	if (planWriteToolUse!=null) {
    		            		String plan=planWriteToolUse.getContent();
    		            		if (plan.startsWith("{") && plan.endsWith("}")) {
    		            			try {
    		            				Map map=JSONUtil.toBean(plan, Map.class);
    		            				if (map.containsKey("content")) {
    		            					plan=String.valueOf(map.get("content"));
    		            				}
    		            			} catch(Throwable t) {}
    		            		}
    		            		text="# [PLAN.MD]\n\n"+plan;
    		            	}
    		            
    		            	
    		            List<ToolUseBlock> toolUseBlockList=finalMsg.getContentBlocks(ToolUseBlock.class);
    		            toolUseBlockList=toolUseBlockList.stream().filter(el->ToolCallState.ASKING.equals(el.getState())).collect(Collectors.toList());
    		            contentBlocks.addAll(toolUseBlockList);
    		            // 可在此处将结果写入数据库
    		            log.info(content.getId()+" save reply message: ");
    		            log.info(text);
    		            List<TypeContentBlock> list=TypeContentBlockUtils.convert(contentBlocks);
    		            Boolean approveNeed=context.get("_approveNeed");
    		            reply(content, JSONUtil.toJsonPrettyStr(list) , text, content.getTaskId(), approveNeed);
    		            if (isApprove) {
    		            	updateApproveById(content.getId(), content.getApproveResult());
    		            }
    		        }
    		   }).doOnError(error -> {
    			   String text="出错了："+error.getLocalizedMessage();
    			   log.error("doOnError： "+text);
    			   List<ContentBlock> contentBlock=ListUtil.toList(TextBlock.builder().text(text).build());
    			   List<TypeContentBlock> list=TypeContentBlockUtils.convert(contentBlock);
    			   reply(content, JSONUtil.toJsonPrettyStr(list), text, content.getTaskId(), null);
    		   }).onErrorResume(error-> {
    			   log.error("onErrorResume",error);
    			   return Flux.just();
    		  });
    }

	public void reply(Long id, String content, String text, String taskId, Boolean approveNeed) {
    	WorkChatContent chatContent=this.findById(id);
    	this.reply(chatContent, content, text, taskId, approveNeed);
    }
	@Transactional(rollbackOn=Throwable.class)
	public void reply(WorkChatContent chatContent, String content, String text, String taskId, Boolean approveNeed) {
		WorkChatContent reply=new WorkChatContent();
    	reply.setWorkChatId(chatContent.getWorkChatId());
    	reply.setAnswerWorkChatContentId(chatContent.getId());
    	reply.setContent(content);
    	reply.setTextContent(text);
    	reply.setCreatedAt(LocalDateTime.now());
    	reply.setRole(AgentChatContent.ROLE_ASSISTANT);
    	reply.setUserId(chatContent.getUserId());
    	reply.setTaskId(taskId);
    	reply.setApproveNeed(approveNeed);
    	workChatContentRepository.save(reply);
	}

	@Transactional(rollbackOn=Throwable.class)
	public void updateApproveById(Long id, boolean approved) {
		workChatContentRepository.updateApproveById(id, approved, LocalDateTime.now());
	}
	
	public Flux<AgentEvent> confirmByAnswerWorkChatContentId(Long workChatContentId, boolean approved) {
		WorkChatContent content=this.findById(workChatContentId);
		List<TypeContentBlock> list=JSONUtil.toList(content.getContent(), TypeContentBlock.class);
		List<TypeContentBlock> toolUseList=list.stream().filter(el ->
			"ToolUse".equals(el.getType()) && "ASKING".equals(((Map)el.getData()).get("state"))
		).collect(Collectors.toList());
		
		if (toolUseList.size()>0) {
			log.info("approve for: ");
			log.info(JSONUtil.toJsonPrettyStr(toolUseList));

	    	List<ConfirmResult> confirmResults = toolUseList.stream()
	    		    .map(toolCall -> new ConfirmResult(
	    		    		approved, 
	    		    		TypeContentBlockUtils.mapToToolUseBlock(toolCall.getData())
	    		    ))
	    		    .toList();
	    	
			UserMessage confirmMsg = UserMessage.builder()
				    .content(TextBlock.builder().text(approved ?"通过":"拒绝").build()) // content 仅用于展示，不决定流程
				    .metadata(Map.of(
				        Msg.METADATA_CONFIRM_RESULTS,
				        confirmResults
				    ))
				    .build();
			content.setApproveResult(approved);
			return reply(content, confirmMsg);
		} else {
			throw new RuntimeException("can not found ask task");
		}
	}
}
