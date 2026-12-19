# 智能体工作室（AgentWorkroom）

一个基于 **AgentScope** 的多智能体协同工作平台。通过“员工（智能体角色）+ 工作空间 + 项目”的组织方式，让多个智能体围绕同一目标协同工作，完成复杂的业务任务。


## 主要功能

- **智能对话**：与多种大模型进行自然语言对话，支持 SSE 流式输出
- **工作协作**：以项目（Workroom）为核心组织多个智能体协同工作，包含权限规则、团队成员与知识库
- **知识库管理（RAG）**：基于 Lucene（smartcn 中文分词）的检索增强生成，支持 PDF / Office 文档解析（PDFBox、POI）
- **定时任务**：支持 CRON、固定间隔、一次性执行的自动任务调度
- **工具集成（MCP）**：支持 Model Context Protocol 工具扩展智能体能力
- **技能（Skill）**：智能体扩展能力，支持文件系统与 Git 仓库类型
- **网络搜索**：内置 Bing 搜索（含限流、冷却、代理配置），通过 Tool 提供给智能体
- **远程通信（XMPP）**：基于 Smack 的 XMPP 通道，支持通过即时通讯协议与智能体对话，内置防机器人回环（BotLoopGuard）
- **渠道管理**：统一管理消息渠道与渠道提供商

## 核心概念

| 概念 | 说明 |
|------|------|
| 大模型 | 系统的 AI 能力来源，支持 OpenAI、DashScope、Anthropic、Gemini、Ollama 等 |
| 员工 | 智能体角色，包含名称、职务、职责描述和关联模型 |
| 工作空间 | 文件和工具的容器，包含 MCP 工具配置和技能配置 |
| 项目 | 工作协作的核心单元，包含工作空间、权限规则、团队成员和知识库 |
| 知识库 | 指定文档目录，支持 RAG 检索，通过 Tool 实现 |
| MCP | 模型上下文协议，用于扩展智能体能力 |
| 技能 | 智能体的扩展能力，支持文件系统和 Git 仓库类型 |
| 定时任务 | 支持 CRON、固定间隔、一次性执行 |
| 渠道 | XMPP 等外部通信通道，让智能体接入即时通讯生态 |


## 截屏

![首页](./agentworkroom-relase/screen/screen001.png)
![对话](./agentworkroom-relase/screen/screen002.png)
![模型设置](./agentworkroom-relase/screen/screen003.png)
![知识库](./agentworkroom-relase/screen/screen005.png)
![XMPP](./agentworkroom-relase/screen/screen006.png)



## 项目结构

```
agentworkroom/
├── agentworkroom-server/     # 后端服务（Spring Boot 4 + Java 21）
│   └── src/main/java/com/jarod/agentworkroom/
│       ├── controller/       # REST 接口（对话、员工、知识库、MCP、技能、定时任务、渠道等）
│       ├── service/          # 业务逻辑（含 agent、rag 子包）
│       ├── repository/       # JPA 数据访问
│       ├── model/            # 实体模型
│       ├── channel/xmpp/     # XMPP 通道实现（基于 Smack）
│       └── websearch/        # 网络搜索（Bing）
├── agentworkroom-web/        # Web 前端（Vue 3 + TypeScript + Element Plus）
│   ├── src/api/              # 接口请求层（axios 封装 + 按业务模块拆分）
│   ├── src/views/            # 页面（对话、工作、设置、帮助）
│   ├── src/store/            # Pinia 状态管理
│   └── _spec/ARCHITECTURE.md # 前端架构规范
└── agentworkroom-tauri/      # 桌面端（Tauri 2 + Vue 3，内嵌 JRE 打包）
```

## 技术栈

### 后端（agentworkroom-server）

| 类别 | 技术 |
|------|------|
| 运行时 | Java 21 |
| 框架 | Spring Boot 4.1（WebMVC、JPA、AspectJ） |
| 智能体框架 | AgentScope 2.0（harness、多模型扩展：OpenAI / DashScope / Anthropic / Gemini / Ollama） |
| 数据库 | H2（文件模式，MySQL 兼容模式）+ Spring Data JPA |
| 连接池 | Druid |
| 全文检索 | Apache Lucene 9（smartcn 中文分词） |
| 文档解析 | PDFBox、POI、jsoup |
| IM 协议 | Smack 4.5（XMPP） |
| 工具库 | Hutool、Lombok |

### 前端（agentworkroom-web）

| 类别 | 技术 |
|------|------|
| 框架 | Vue 3（`<script setup>` + TypeScript） |
| 构建 | Vite 5 |
| UI | Element Plus + @element-plus/icons-vue |
| 状态管理 | Pinia |
| 路由 | Vue Router 4 |
| HTTP | Axios（统一拦截器封装） |
| 流式通信 | @microsoft/fetch-event-source（SSE） |
| 编辑器 | md-editor-v3（Markdown）、CodeMirror 6（JSON） |
| 代码质量 | ESLint、Prettier、Stylelint |

### 桌面端（agentworkroom-tauri）

| 类别 | 技术 |
|------|------|
| 桌面框架 | Tauri 2（Rust） |
| 前端 | Vue 3 + TypeScript + Vite |
| 打包 | 内嵌 JRE，随桌面端分发后端服务 |

## 快速开始

### 环境要求

- JDK 21
- Node.js 18+
- Maven 3.9+

### 启动后端

```bash
cd agentworkroom-server
mvn spring-boot:run
# 服务默认运行在 http://localhost:12888
```

### 启动前端

```bash
cd agentworkroom-web
npm install
npm run dev
```

## 使用流程

1. **配置大模型**：设置 → 大模型，添加模型配置
2. **配置员工**：设置 → 员工，创建智能体角色
3. **配置工作空间**：设置 → 工作空间，设置文件和工具
4. **配置项目**：设置 → 项目，创建工作协作单元
5. **开始使用**：在对话或工作界面与智能体交互

## 使用技巧

- **文件**：将相关文件放到项目目录下，Agent 可以直接读取，无需在对话中上传。
- **对话**：不要指定方法、技术、过程等，直接告诉 Agent 目的，例如“*在京东上查询一下 A4 打印纸的价格，要京东物流并且能够明日送达，导成一个 excel 给我。*”



## 免安装运行

- **包含JDK（win64）**：下载后解压缩即可  
百度网盘：https://pan.baidu.com/s/1zljdZ-VJvp6l30s73g9qDw?pwd=r5wm 提取码: r5wm  
夸克网盘：https://pan.quark.cn/s/0059eb1c721e 提取码：djv1  
- **仅JAR文件**：下载后，需要JDK 21环境，执行
```
java -jar app.jar
```
打开 http://localhost:12888  
百度网盘：https://pan.baidu.com/s/15E8Ch3HJYC-QpDg21WWRkA?pwd=gjhp 提取码: gjhp  
夸克网盘：https://pan.quark.cn/s/3c2d56779d68 提取码：m7fe  

## Skill推荐
***
- **find-skills**

##  本地部署推荐
***
- **模型**：[qwen4(MoE)](https://ollama.com/library/qwen4)  
- **TTS**：[qwen3-TTS（语音克隆，语音设计，10种主要语言，粤语、四川话、上海话、闽南语、客家话等多种方言‌）](https://github.com/QwenLM/Qwen3-TTS)  
- **图片和视频**：[minimax（画质/指令理解）](https://www.minimax.cn/)[h3-ncnn-vulkan（支持低显存）](https://github.com/nihui/h3-ncnn-vulkan)  
- **国内模型库和数据集**：[魔搭社区（下载速度快）](https://modelscope.cn/)


## 其它项目

- **零代码**
- **数字人**

## 关于 wx:jarodZG

- 25⁺年开发经验，兼具技术架构、团队管理和项目交付能力。擅长复杂问题解决、资源整合及需求落地，能够从业务目标出发，将需求结合技术转化为最佳解决方案。
- 深度理解AI技术，能够将AI与企业业务融合。通过AI驱动业务和流程优化与效率提升，增强企业和个体技术竞争力，协助企业和个体把握AI时代的发展机遇。
