package com.jarod.agentworkroom.service.agent.channel.xmpp;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.jarod.agentworkroom.model.ChannelProvider;

import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class XMPPChannelService {
	
	private Map<Long,XMPPChannel> channelMap=new HashMap<>();
	public void start(ChannelProvider channelProvider) throws Exception {
		this.stop(channelProvider.getId());
		if (channelProvider.isEnabled()) {
			XMPPChannel channel=new XMPPChannel(channelProvider);
			channel.start();
			channelMap.put(channelProvider.getId(), channel);
		}
	}
	public void stop(Long id) throws Exception {
		XMPPChannel channel=channelMap.remove(id);
		if (channel!=null) {
			channel.stop();
		}
	}
	public boolean contain(Long id) {
		return channelMap.containsKey(id);
	}
	public XMPPChannel getChannel(Long id) {
		return channelMap.get(id);
	}
	
	public void init() {
		
	}
}