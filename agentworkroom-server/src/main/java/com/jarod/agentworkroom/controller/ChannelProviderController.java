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

import com.jarod.agentworkroom.model.ChannelProvider;
import com.jarod.agentworkroom.service.ChannelProviderService;

@RestController
@RequestMapping("/api/channel-provider")
public class ChannelProviderController {

    @Autowired
    private ChannelProviderService channelProviderService;

    /**
     * 新增通信提供商
     */
    @PostMapping
    public Object add(@RequestBody ChannelProvider channelProvider) throws Exception {
        return channelProviderService.add(channelProvider);
    }

    /**
     * 修改通信提供商
     */
    @PutMapping
    public Object update(@RequestBody ChannelProvider channelProvider) throws Exception {
        return channelProviderService.update(channelProvider);
    }

    /**
     * 根据ID删除通信提供商
     */
    @DeleteMapping("/{id}")
    public Object delete(@PathVariable Long id) throws Exception {
        channelProviderService.deleteById(id);
        return null;
    }

    /**
     * 根据ID查询通信提供商
     */
    @GetMapping("/{id}")
    public Object findById(@PathVariable Long id) {
        return channelProviderService.findById(id);
    }

    /**
     * 查询所有通信提供商
     */
    @GetMapping
    public Object findAll() {
        return channelProviderService.findAll();
    }
}