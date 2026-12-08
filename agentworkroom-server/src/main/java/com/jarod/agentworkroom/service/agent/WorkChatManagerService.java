package com.jarod.agentworkroom.service.agent;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import org.apache.poi.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jarod.agentworkroom.bean.agentscope.HarnessAgentHolder;
import com.jarod.agentworkroom.model.Employee;
import com.jarod.agentworkroom.model.Llm;
import com.jarod.agentworkroom.model.LlmModel;
import com.jarod.agentworkroom.model.Mcp;
import com.jarod.agentworkroom.model.Skill;
import com.jarod.agentworkroom.model.WorkChat;
import com.jarod.agentworkroom.model.WorkChatContent;
import com.jarod.agentworkroom.model.Workroom;
import com.jarod.agentworkroom.model.Workspace;
import com.jarod.agentworkroom.repository.EmployeeRepository;
import com.jarod.agentworkroom.repository.LlmModelRepository;
import com.jarod.agentworkroom.repository.LlmRepository;
import com.jarod.agentworkroom.repository.McpRepository;
import com.jarod.agentworkroom.repository.SkillRepository;
import com.jarod.agentworkroom.repository.WorkChatRepository;
import com.jarod.agentworkroom.repository.WorkroomRepository;
import com.jarod.agentworkroom.repository.WorkspaceRepository;
import com.jarod.agentworkroom.service.agent.channel.xmpp.XmppToolService;
import com.jarod.agentworkroom.service.rag.RagToolService;
import com.jarod.agentworkroom.utils.CollectionUtils;
import com.jarod.agentworkroom.utils.PathUtils;
import com.jarod.agentworkroom.websearch.service.SearchProxy;

import cn.hutool.json.JSONUtil;
import io.agentscope.core.agent.RuntimeContext;
import io.agentscope.core.permission.PermissionContextState;
import io.agentscope.core.permission.PermissionMode;
import io.agentscope.core.skill.repository.FileSystemSkillRepository;
import io.agentscope.core.skill.repository.GitSkillRepository;
import io.agentscope.core.state.JsonFileAgentStateStore;
import io.agentscope.core.tool.ToolGroup;
import io.agentscope.core.tool.Toolkit;
import io.agentscope.harness.agent.HarnessAgent;
import io.agentscope.harness.agent.IsolationScope;
import io.agentscope.harness.agent.filesystem.spec.LocalFilesystemSpec;
import io.agentscope.harness.agent.memory.compaction.CompactionConfig;
import io.agentscope.harness.agent.subagent.SubagentDeclaration;
import io.agentscope.harness.agent.tools.McpServerConfig;
import io.agentscope.harness.agent.tools.ToolsConfig;
import io.agentscope.harness.agent.workspace.LocalFsMode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class WorkChatManagerService {
    @Autowired
    private WorkChatRepository workChatRepository;
    @Autowired
    private WorkspaceRepository workspaceRepository;
    @Autowired
    private WorkroomRepository workroomRepository;
    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private McpRepository mcpRepository;
    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private LlmRepository llmRepository;
    @Autowired
    private LlmModelRepository llmModelRepository;
    
    @Autowired
    private AgentScopeService agentScopeService;
    
    @Autowired
    private SearchProxy searchProxy;
    @Autowired
    private RagToolService ragToolService;
    @Autowired
    private XmppToolService xmppToolService;
    
    
	
	private Map<Long,HarnessAgentHolder> agentMap=new HashMap<>();
	public HarnessAgent getAgent(Long workChatId) {
		synchronized (this) {
			HarnessAgentHolder agent=agentMap.get(workChatId);
			if (agent==null) {
				agent=new HarnessAgentHolder(workChatId, this.buildAgent(workChatId));
				agentMap.put(workChatId, agent);
			} else {
				agent.setCreateAt(System.currentTimeMillis());
			}
			return agent.getAgent();
		}
	}
	private Path getStorePath(Long workRoomId, Long workChatId) {
		Path path=Paths.get("./.agentscope/workchat/room_"+workRoomId+"/session_"+workChatId);
		return path;
	}
	public RuntimeContext buildRuntimeContext(WorkChatContent content) {
		return buildRuntimeContext(content.getWorkChatId(),content.getTaskId(),content.getUserId());
	}
	public AgentContext buildAgentContext(WorkChatContent content) {
		WorkChat workChat=workChatRepository.findById(content.getWorkChatId()).get();
		Workroom workroom=workroomRepository.findById(workChat.getWorkroomId()).get();
		Workspace workspace=workspaceRepository.findById(workroom.getWorkspaceId()).get();
		AgentContext agentContext=new AgentContext();
		agentContext.setWorkroomPath(workroom.getFilePath());
		agentContext.setWorkspacePath(workspace.getLocation());
		if (workroom.getKnowledges()!=null && workroom.getKnowledges().size()>0) {
			agentContext.setKownledgeIds(workroom.getKnowledges().stream().map(el->el.getId()).collect(Collectors.toSet()));
		}
		agentContext.setChannelProviderId(content.getChannelProviderId());
		return agentContext;
	}
	public RuntimeContext buildRuntimeContext(Long workChatId, String taskId, String userId) {
		String sessionId="work_chat_"+workChatId+"_"+taskId;
    	RuntimeContext context=RuntimeContext.builder()
    			.sessionId(sessionId)
    			.userId(userId)
    			.build();
    	return context;
	}
	private HarnessAgent buildAgent(Long workChatId) {
		WorkChat workChat=workChatRepository.findById(workChatId).get();
		Workroom workroom=workroomRepository.findById(workChat.getWorkroomId()).get();
		Workspace workspace=workspaceRepository.findById(workroom.getWorkspaceId()).get();
		
		Employee employeeManager=employeeRepository.findById(workroom.getManagerId()).get();
		
		LlmModel employeeManagerLlmModel=llmModelRepository.findById(employeeManager.getLlmModelId()).get();
		Llm employeeManagerLlm=llmRepository.findById(employeeManagerLlmModel.getLlmId()).get();
		
		
		ToolsConfig toolsConfig = new ToolsConfig();
		if (workspace.getMcps()!=null && workspace.getMcps().size()>0) {
			Map<String, McpServerConfig> mcpServers = new LinkedHashMap<>();
			for (Mcp mcp:workspace.getMcps()) {
		        McpServerConfig mcpServer = new McpServerConfig();
		        
		        if (StringUtil.isNotBlank(mcp.getArgs())) {
			        mcpServer.setArgs(JSONUtil.toList(mcp.getArgs(), String.class));
		        }
		        mcpServer.setCommand(mcp.getCommand());
		        mcpServer.setEnv(CollectionUtils.toMapString(mcp.getEnv()));
		        mcpServer.setHeaders(CollectionUtils.toMapString(mcp.getHeaders()));
		        mcpServer.setInitializationTimeout(Duration.ofSeconds(mcp.getInitializationTimeout()));
		        mcpServer.setQueryParams(CollectionUtils.toMapString(mcp.getQueryParams()));
		        mcpServer.setTimeout(Duration.ofSeconds(mcp.getTimeout()));
		        mcpServer.setTransport(mcp.getTransport());
		        mcpServer.setUrl(mcp.getUrl());
		        mcpServer.setDefaultToolsEnabled(mcp.getToolsEnabled());
		        
		        log.info("add mcp "+mcp.getName());
		        log.info(JSONUtil.toJsonPrettyStr(mcpServer));
		        mcpServers.put(mcp.getName(), mcpServer);
			}
			toolsConfig.setMcpServers(mcpServers);
		}
		
		PermissionContextState permissionContextState = PermissionContextState.builder()
                .mode(PermissionMode.fromString(workroom.getPermissionRule()))
                .build();
		
		Toolkit toolkit = new Toolkit();
		
		toolkit.createToolGroup(
			    "web_search",  "网络搜索与读取工具", true
			);
		toolkit.registration()
		    .tool(searchProxy).group("web_search").apply();
		
		toolkit.createToolGroup(
			    "kownledge_search", "知识库搜索工具", true
			);
		toolkit.registration()
		    .tool(ragToolService).group("kownledge_search").apply();

		toolkit.createToolGroup(
			    "work", "工作工具", true
			);
		toolkit.registration()
		    .tool(xmppToolService).group("work").apply();
		
		toolkit.registerMetaTool();
		
		
		
		HarnessAgent.Builder builder=HarnessAgent.builder()
			.name(employeeManager.getName())
			.agentId(employeeManager.getName())
			.description(employeeManager.getDescript())
			.sysPrompt(employeeManager.getPrompt())
			.model(agentScopeService.buildChatModel(employeeManagerLlm, employeeManagerLlmModel, employeeManager.getDefaultTemperature(), employeeManager.getDefaultTopP()))
			.workspace(Paths.get(workspace.getLocation()))
			.compaction(CompactionConfig.builder()
                  .triggerMessages(50)
                  .keepMessages(20)
                  .build())
			.filesystem(new LocalFilesystemSpec()
				  .project(Paths.get(workroom.getFilePath()))
				  .mode(LocalFsMode.ROOTED)
			      .inheritEnv(true)
				  .isolationScope(IsolationScope.SESSION)
					)
			.stateStore(new JsonFileAgentStateStore(
                    this.getStorePath(workroom.getId(),workChat.getId()))
            )
			.enablePlanMode(workroom.isEnablePlan())
			.permissionContext(permissionContextState)
			.disableWebTools()
			.enableTaskList()
			.allowShellInPlanMode(true)
			.toolkit(toolkit)
			.toolsConfig(toolsConfig)
			.enablePendingToolRecovery(true)
			.maxIters(10);
		
		
		
		List<Path> skillPaths=null;
		try {
			skillPaths=PathUtils.findPaths(workspace.getLocation(), "skills", 3, false);
		} catch (Throwable t) {
			log.error("find skills error", t);
		}
		if (skillPaths!=null && skillPaths.size()>0) {
			for (Path skillPath:skillPaths) {
				log.info("skills: "+skillPath.toAbsolutePath());
				builder.skillRepository(new FileSystemSkillRepository(skillPath));
			}
		}
		
		if (workspace.getSkills()!=null && workspace.getSkills().size()>0) {
			for (Skill skill:workspace.getSkills()) {
				if ("file".equals(skill.getType())) {
					log.info("fileSystemSkillRepository "+skill.getLocation());
					builder.skillRepository(new FileSystemSkillRepository(Path.of(skill.getLocation())));
				} else if ("git".equals(skill.getType())) {
					log.info("gitSkillRepository "+skill.getLocation());
					builder.skillRepository(new GitSkillRepository(skill.getLocation()));
				}
			}
		}
		if (workroom.getEmployes()!=null && workroom.getEmployes().size()>0) {
			for (Employee employee:workroom.getEmployes()) {
				LlmModel employeeLlmModel=llmModelRepository.findById(employee.getLlmModelId()).get();
				Llm employeeLlm=llmRepository.findById(employeeLlmModel.getLlmId()).get();
				String model=agentScopeService.register(employeeLlm, employeeLlmModel);
				builder.subagent(
						SubagentDeclaration.builder()
						.name(employee.getName()) // 对应 agent_spawn 时的 agent_id
						.model(model)
						.description(employee.getDescript())
					    .inlineAgentsBody(employee.getPrompt())
					    .inheritParentPermissions(true)
					    .persistSession(true)
					    .enablePendingToolRecovery(true)
					    .steps(10)
					    .temperature(employee.getDefaultTemperature())
					    .topP(employee.getDefaultTopP())
					    .build()
					);
			}
		}
		
		HarnessAgent agent=builder.build();
		System.out.println(agent.getToolkit().getToolNames());
		return agent;
	}
	public void removeAgent(Long workChatId) {
		synchronized (this) {
			HarnessAgentHolder agent=agentMap.remove(workChatId);
			if (agent!=null) {
				agent.getAgent().close();
			}
		}
	}
}
