package com.jarod.agentworkroom.service.agent.channel.xmpp;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jarod.agentworkroom.model.ChannelProvider;
import com.jarod.agentworkroom.model.WorkChat;
import com.jarod.agentworkroom.repository.ChannelProviderRepository;
import com.jarod.agentworkroom.service.WorkChatService;
import com.jarod.agentworkroom.service.agent.AgentContext;

import cn.hutool.extra.spring.SpringUtil;
import io.agentscope.core.tool.Tool;

@Service
public class XmppToolService {
	private WorkChatService workChatService_;
	private XMPPChannelService channelService_;
	private ChannelProviderRepository channelProviderRepository_;
	
	private WorkChatService getWorkChatService() {
		if (workChatService_==null) {
			workChatService_=SpringUtil.getBean(WorkChatService.class);
		}
		return workChatService_;
	}
	private XMPPChannelService getXMPPChannelService() {
		if (channelService_==null) {
			channelService_=SpringUtil.getBean(XMPPChannelService.class);
		}
		return channelService_;
	}
	private ChannelProviderRepository getChannelProviderRepository() {
		if (channelProviderRepository_==null) {
			channelProviderRepository_=SpringUtil.getBean(ChannelProviderRepository.class);
		}
		return channelProviderRepository_;
	}
	
	@Tool(
            name = "work_list",
            description = "返回所有的工作ID和名称"
        )
    public String work_list(AgentContext agentContext) {
		if (agentContext.getChannelProviderId()==null) {
			return "当前会话不支持工作工具";
		}
	    List<WorkChat> workChatList = getWorkChatService().findAll();
	    if (workChatList==null || workChatList.isEmpty()) {
	    	return "未找到工作";
	    } else {
		   	StringBuffer info=new StringBuffer();
		   	workChatList.stream().forEach(el->{
		   		info.append("ID：");
		    	info.append(el.getId());
		   		info.append(" 名称：");
		    	info.append(el.getName());
		    	info.append("\n");
		   	});
		   	return info.toString();
	    }
		
	}
	
	@Tool(
            name = "work_get_current",
            description = "获取当前的工作ID和名称"
        )
    public String work_get_current(AgentContext agentContext) {
		if (agentContext.getChannelProviderId()==null) {
			return "当前会话不支持工作工具";
		}
		String result=null;
		if (getXMPPChannelService().contain(agentContext.getChannelProviderId())) {
			XMPPChannel channel=getXMPPChannelService().getChannel(agentContext.getChannelProviderId());
			WorkChat workChat=getWorkChatService().findById(channel.getChannelProvider().getWorkChatId());
			if (workChat!=null) {
				result=workChat.getId()+":"+workChat.getName();
			} else {
				result="未找到工作信息";
			}
		} else {
			result="当前没有工作信息";
		}
		return result;
	}
	
	@Tool(
            name = "work_set",
            description = "通过工作ID设置当前的工作"
        )
    public String work_set(Long id, AgentContext agentContext) {
		if (agentContext.getChannelProviderId()==null) {
			return "当前会话不支持工作工具";
		}
		String result=null;
		if (getXMPPChannelService().contain(agentContext.getChannelProviderId())) {
			XMPPChannel channel=getXMPPChannelService().getChannel(agentContext.getChannelProviderId());
			channel.getChannelProvider().setWorkChatId(id);
			getChannelProviderRepository().updateWorkChatIdById(channel.getChannelProvider().getId(), id);
			return "工作设置成功";
		} else {
			result="当前没有工作信息";
		}
		return result;
	}
}
