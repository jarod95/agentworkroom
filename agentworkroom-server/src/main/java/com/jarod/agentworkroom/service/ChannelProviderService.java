package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import com.jarod.agentworkroom.model.ChannelProvider;
import com.jarod.agentworkroom.repository.ChannelProviderRepository;
import com.jarod.agentworkroom.service.agent.channel.xmpp.XMPPChannelService;

@Service
public class ChannelProviderService {

    @Autowired
    private ChannelProviderRepository channelProviderRepository;
    @Autowired
    private XMPPChannelService xmppChannelService;

    /**
     * 新增通信提供商
     */
    @Transactional(rollbackOn=Throwable.class)
    public ChannelProvider add(ChannelProvider channelProvider) throws Exception {
    	channelProvider = channelProviderRepository.save(channelProvider);
        xmppChannelService.start(channelProvider);
        return channelProvider;
    }

    /**
     * 修改通信提供商
     */
    @Transactional(rollbackOn=Throwable.class)
    public ChannelProvider update(ChannelProvider channelProvider) throws Exception {
    	channelProvider = channelProviderRepository.save(channelProvider);
    	xmppChannelService.start(channelProvider);
        return channelProvider;
    }

    /**
     * 根据ID删除通信提供商
     */
    @Transactional(rollbackOn=Throwable.class)
    public void deleteById(Long id) throws Exception {
        channelProviderRepository.deleteById(id);
    	xmppChannelService.stop(id, true);
    }

    /**
     * 根据ID查询通信提供商
     */
    public ChannelProvider findById(Long id) {
        return channelProviderRepository.findById(id).orElse(null);
    }

    /**
     * 查询所有通信提供商
     */
    public List<ChannelProvider> findAll() {
        return channelProviderRepository.findAll();
    }
}