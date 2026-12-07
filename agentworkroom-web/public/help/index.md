# 智能体工作平台（AgentWorkroom）
***
是一个基于 JavaAgentScope 的企业级智能体系统，可以通过多智能体协同工作来完成复杂的业务任务。


## 主要功能
***
- **智能对话**：与多种大模型进行自然语言对话
- **工作协作**：通过项目组织多个智能体协同工作
- **知识库管理**：基于lucene的检索增强生成（RAG）
- **定时任务**：支持定时自动执行任务
- **工具集成**：支持 MCP（Model Context Protocol）工具扩展


## 核心概念
***
- **大模型**：系统的 AI 能力来源，支持 OpenAI、DashScope、Anthropic、Gemini、Ollama 等
- **员工**：智能体角色，包含名称、职务、职责描述和关联模型
- **工作空间**：文件和工具的容器，包含 MCP 工具配置和技能配置
- **项目**：工作协作的核心单元，包含工作空间、权限规则、团队成员和知识库
- **知识库**：指定文档目录，支持 RAG 检索，通过Tool实现
- **MCP**：模型上下文协议，用于扩展智能体能力
- **技能**：智能体的扩展能力，支持文件系统和 Git 仓库类型
- **定时任务**：支持 CRON、固定间隔、一次性执行
- **网络搜素**：内置bing搜素，通过Tool实现


## 使用流程
***
1. **配置大模型**：进入设置 → 大模型，添加模型配置
2. **配置员工**：进入设置 → 员工，创建智能体角色
3. **配置工作空间**：进入设置 → 工作空间，设置文件和工具
4. **配置项目**：进入设置 → 项目，创建工作协作单元
5. **开始使用**：在对话或工作界面与智能体交互


## 推荐Skill
***
- **AI浏览器**：[ego-lite](https://github.com/citrolabs/ego-lite)
- **find-skills**：[vercel-labs skills](https://github.com/vercel-labs/skills)

##  本地部署推荐
***
- **模型**：[qwen4](https://ollama.com/library/qwen4)
- **声音**：[Qwen3-TTS](https://github.com/QwenLM/Qwen3-TTS)
- **图片视频**：[minimax](https://www.minimax.cn/) / [h3-ncnn-vulkan](https://github.com/nihui/h3-ncnn-vulkan)
- **工作流平台**：[ComfyUI](https://github.com/Comfy-Org/ComfyUI)

##  使用技巧
***
- **工作**：不要指定方法,技术,过程等，直接告诉Agent目的，例如“我要生成word和ppt”。
- **文件**：将项目相关文件放到项目目录下。