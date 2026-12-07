package com.jarod.agentworkroom.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jarod.agentworkroom.model.Channel;
import com.jarod.agentworkroom.service.ChannelService;

@RestController
@RequestMapping("/api/channel")
public class ChannelController {

    @Autowired
    private ChannelService channelService;

    /**
     * 新增通信
     */
    @PostMapping
    public Object add(@RequestBody Channel channel) {
        return channelService.add(channel);
    }

    /**
     * 修改通信
     */
    @PutMapping
    public Object update(@RequestBody Channel channel) {
        return channelService.update(channel);
    }

    /**
     * 根据ID删除通信
     */
    @DeleteMapping("/{id}")
    public Object delete(@PathVariable Long id) {
        channelService.deleteById(id);
        return null;
    }

    /**
     * 根据ID查询通信
     */
    @GetMapping("/{id}")
    public Object findById(@PathVariable Long id) {
        return channelService.findById(id);
    }

    /**
     * 查询所有通信
     */
    @GetMapping
    public Object findAll() {
        return channelService.findAll();
    }
}