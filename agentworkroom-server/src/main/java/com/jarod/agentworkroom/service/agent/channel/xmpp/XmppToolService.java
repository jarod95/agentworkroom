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
            name = "project_list",
            description = "返回所有的工作项目名称和ID"
        )
    public String project_list() {
    	List<WorkChat> workChatList = getWorkChatService().findAll();
    	if (workChatList==null || workChatList.isEmpty()) {
    		return "未找到工作项目";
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
            name = "project_set",
            description = "通过工作项目ID设置当前的工作项目"
        )
    public String project_set(Long id, AgentContext agentContext) {
		String result=null;
		if (agentContext.getChannelProviderId()==null || !getXMPPChannelService().contain(id)) {
	    	if (id!=null) {
	    		WorkChat workChat=getWorkChatService().findById(id);
	    		if (workChat!=null) {
	    			ChannelProvider provider=getXMPPChannelService().getChannel(agentContext.getChannelProviderId()).getChannelProvider();
	    			provider.setWorkChatId(id);
	    			getChannelProviderRepository().updateWorkChatIdById(provider.getId(), id);
	    		} else {
	    			result="未找ID为"+id+"的到工作项目";
	    		}
	    	} else {
	    		result="ID不能为空";
	    	}
		} else {
			result="未找到通讯提供商";
		}
		return result;
	}
}
