package com.jarod.agentworkroom.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jarod.agentworkroom.websearch.service.SearchProxy;

@RestController
@RequestMapping("/api/websearch")
public class WebSearchController {

    @Autowired
    private SearchProxy searchProxy;

    /**
     * 根据ID查询大模型供应商
     */
    @GetMapping("/")
    public Object search(@RequestParam String key) {
        return searchProxy.search(key);
    }
}
