package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import com.jarod.agentworkroom.model.Channel;
import com.jarod.agentworkroom.repository.ChannelRepository;

@Service
public class ChannelService {

    @Autowired
    private ChannelRepository channelRepository;

    /**
     * 新增通信
     */
    @Transactional(rollbackOn=Throwable.class)
    public Channel add(Channel channel) {
        return channelRepository.save(channel);
    }

    /**
     * 修改通信
     */
    @Transactional(rollbackOn=Throwable.class)
    public Channel update(Channel channel) {
        return channelRepository.save(channel);
    }

    /**
     * 根据ID删除通信
     */
    @Transactional(rollbackOn=Throwable.class)
    public void deleteById(Long id) {
        channelRepository.deleteById(id);
    }

    /**
     * 根据ID查询通信
     */
    public Channel findById(Long id) {
        return channelRepository.findById(id).orElse(null);
    }

    /**
     * 查询所有通信
     */
    public List<Channel> findAll() {
        return channelRepository.findAll();
    }
}