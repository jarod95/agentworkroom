package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jarod.agentworkroom.model.ChannelProvider;
import com.jarod.agentworkroom.repository.ChannelProviderRepository;

@Service
public class ChannelProviderService {

    @Autowired
    private ChannelProviderRepository channelProviderRepository;

    /**
     * 新增通信提供商
     */
    @Transactional
    public ChannelProvider add(ChannelProvider channelProvider) {
        return channelProviderRepository.save(channelProvider);
    }

    /**
     * 修改通信提供商
     */
    @Transactional
    public ChannelProvider update(ChannelProvider channelProvider) {
        return channelProviderRepository.save(channelProvider);
    }

    /**
     * 根据ID删除通信提供商
     */
    @Transactional
    public void deleteById(Long id) {
        channelProviderRepository.deleteById(id);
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