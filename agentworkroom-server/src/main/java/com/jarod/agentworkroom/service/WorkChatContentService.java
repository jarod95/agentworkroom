package com.jarod.agentworkroom.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jarod.agentworkroom.bean.agentscope.TypeContentBlock;
import com.jarod.agentworkroom.bean.agentscope.TypeContentBlockUtils;
import com.jarod.agentworkroom.model.AgentChatContent;
import com.jarod.agentworkroom.model.WorkChatContent;
import com.jarod.agentworkroom.repository.WorkChatContentRepository;
import com.jarod.agentworkroom.service.agent.WorkChatManagerService;

import cn.hutool.json.JSONUtil;
import io.agentscope.core.agent.RuntimeContext;
import io.agentscope.core.event.ConfirmResult;
import io.agentscope.core.message.GenerateReason;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.TextBlock;
import io.agentscope.core.message.ToolCallState;
import io.agentscope.core.message.ToolUseBlock;
import io.agentscope.core.message.UserMessage;
import io.agentscope.harness.agent.HarnessAgent;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class WorkChatContentService {

    @Autowired
    private WorkChatContentRepository workChatContentRepository;
    @Autowired
    private WorkChatManagerService workChatManagerService;

    /**
     * 新增工作聊天内容
     */
    @Transactional
    public WorkChatContent add(WorkChatContent workChatContent) {
    	workChatContent.setRole(AgentChatContent.ROLE_USER);
    	workChatContent.setCreatedAt(LocalDateTime.now());
    	workChatContent.setUserId("0");
        return workChatContentRepository.save(workChatContent);
    }

    /**
     * 根据ID删除工作聊天内容
     */
    @Transactional
    public void deleteById(Long id) {
        workChatContentRepository.deleteById(id);
    }

    /**
     * 根据WorkChatID删除工作聊天内容
     */
    @Transactional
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
    public WorkChatContent findByAnswerWorkChatContentId(Long answerWorkChatContentId) {
        return workChatContentRepository.findByAnswerWorkChatContentId(answerWorkChatContentId);
    }

    /**
     * 根据工作聊天内容ID查询其后聊天内容
     */
    public List<WorkChatContent> findByIdGreaterThanEqual(Long id) {
		return workChatContentRepository.findByIdGreaterThanEqual(id);
	}

	public void reply(Long id, String content, String text, String taskId, Boolean approveNeed) {
    	WorkChatContent chatContent=this.findById(id);
    	this.reply(chatContent, content, text, taskId, approveNeed);
    }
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

	public int confirmByAnswerWorkChatContentId(Long workChatContentId, boolean approved) {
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
	    	
			HarnessAgent agent=workChatManagerService.getAgent(content.getWorkChatId());
	    	RuntimeContext context=workChatManagerService.buildRuntimeContext(content);
	    	
			UserMessage confirmMsg = UserMessage.builder()
				    .content(TextBlock.builder().text(approved ?"通过":"拒绝").build()) // content 仅用于展示，不决定流程
				    .metadata(Map.of(
				        Msg.METADATA_CONFIRM_RESULTS,
				        confirmResults
				    ))
				    .build();
			Msg msg=agent.call(confirmMsg, context).block();

			workChatContentRepository.updateApproveById(workChatContentId, approved, LocalDateTime.now());
			
			GenerateReason reason = msg.getGenerateReason();

			
			if (reason == GenerateReason.PERMISSION_ASKING) {
				List<ToolUseBlock> toolUse=msg.getContentBlocks(ToolUseBlock.class);
				toolUse=toolUse.stream().filter( el -> el.getState() == ToolCallState.ASKING).collect(Collectors.toList());
				
				content.setId(null);
				content.setApproveNeed(true);
				content.setContent(JSONUtil.toJsonPrettyStr(TypeContentBlockUtils.convert(toolUse)));
				content.setTextContent(toolUse.stream().map(el->el.getContent()).collect(Collectors.joining(System.lineSeparator())));
				
				workChatContentRepository.save(content);
			}
		}
		
		return toolUseList.size();
	}
}
