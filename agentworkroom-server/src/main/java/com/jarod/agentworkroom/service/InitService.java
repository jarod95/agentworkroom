package com.jarod.agentworkroom.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jarod.agentworkroom.model.Llm;

import lombok.extern.slf4j.Slf4j;

/**
 * 初始化服务
 *
 * 服务启动后检查大模型供应商表是否有数据，
 * 如果没有数据，则初始化默认的供应商列表。
 */
@Slf4j
@Service
public class InitService implements ApplicationRunner {

    @Autowired
    private LlmService llmService;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<Llm> llmList = llmService.findAll();
        if (llmList != null && !llmList.isEmpty()) {
            log.info("大模型供应商数据已存在，跳过初始化，当前数量: {}", llmList.size());
            return;
        }

        log.info("大模型供应商数据为空，开始初始化默认供应商数据...");

        // Ollama
        Llm ollama = new Llm();
        ollama.setName("Ollama");
        ollama.setProvider("ollama");
        ollama.setBaseUrl("http://localhost:11434");
        llmService.add(ollama);

        // OpenAI
        Llm openai = new Llm();
        openai.setName("OpenAI");
        openai.setProvider("openai");
        openai.setBaseUrl("https://api.openai.com/v1");
        llmService.add(openai);

        // 智谱GLM
        Llm glm = new Llm();
        glm.setName("智谱GLM");
        glm.setProvider("openai");
        glm.setBaseUrl("https://open.bigmodel.cn/api/paas/v4");
        llmService.add(glm);

        // 月之暗面Kimi
        Llm kimi = new Llm();
        kimi.setName("月之暗面Kimi");
        kimi.setProvider("openai");
        kimi.setBaseUrl("https://api.moonshot.cn/v1");
        llmService.add(kimi);

        // MiniMax
        Llm minimax = new Llm();
        minimax.setName("MiniMax");
        minimax.setProvider("openai");
        minimax.setBaseUrl("https://api.minimaxi.com/v1");
        llmService.add(minimax);

        // 阿里云DashScope
        Llm dashscope = new Llm();
        dashscope.setName("阿里云DashScope");
        dashscope.setProvider("dashscope");
        dashscope.setBaseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1");
        llmService.add(dashscope);

        // 谷歌Gemini
        Llm gemini = new Llm();
        gemini.setName("谷歌Gemini");
        gemini.setProvider("gemini");
        gemini.setBaseUrl("https://generativelanguage.googleapis.com/v1beta");
        llmService.add(gemini);

        // Anthropic Claude
        Llm anthropic = new Llm();
        anthropic.setName("Anthropic Claude");
        anthropic.setProvider("anthropic");
        anthropic.setBaseUrl("https://api.anthropic.com/v1");
        llmService.add(anthropic);

        // DeepSeek
        Llm deepseek = new Llm();
        deepseek.setName("DeepSeek");
        deepseek.setProvider("deepseek");
        deepseek.setBaseUrl("https://api.deepseek.com/v1");
        llmService.add(deepseek);

        log.info("默认大模型供应商数据初始化完成，共初始化 9 条数据");
    }
}
