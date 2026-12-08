package com.jarod.agentworkroom.service.agent.channel.xmpp;

import java.util.List;
import java.util.stream.Collectors;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSession;

import org.apache.commons.lang3.StringUtils;
import org.jivesoftware.smack.ConnectionConfiguration;
import org.jivesoftware.smack.ReconnectionManager;
import org.jivesoftware.smack.filter.StanzaTypeFilter;
import org.jivesoftware.smack.packet.Message;
import org.jivesoftware.smack.packet.MessageBuilder;
import org.jivesoftware.smack.packet.Stanza;
import org.jivesoftware.smack.tcp.XMPPTCPConnection;
import org.jivesoftware.smack.tcp.XMPPTCPConnectionConfiguration;
import org.jxmpp.jid.EntityBareJid;
import org.jxmpp.jid.impl.JidCreate;

import com.jarod.agentworkroom.model.ChannelProvider;
import com.jarod.agentworkroom.model.WorkChatContent;
import com.jarod.agentworkroom.service.WorkChatContentService;

import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.extra.spring.SpringUtil;
import io.agentscope.core.event.AgentEvent;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;

@Slf4j
public class XMPPChannel {
	private ChannelProvider channelProvider = null;
	private XMPPTCPConnection connection = null;
	private WorkChatContentService workChatContentService;
	
	public XMPPChannel(ChannelProvider channelProvider) {
		super();
		this.channelProvider = channelProvider;
		this.workChatContentService = SpringUtil.getBean(WorkChatContentService.class);
	}
	
	public ChannelProvider getChannelProvider() {
		return channelProvider;
	}

	public void start() throws Exception {
		if (!channelProvider.isEnabled()) {
			throw new Exception("channel is disabled!");
		}
		log.info(channelProvider.getUsername()+"@"+channelProvider.getHost()+ " start");
		XMPPTCPConnectionConfiguration config =
                XMPPTCPConnectionConfiguration.builder()
                        .setXmppDomain(channelProvider.getHost())
                        .setHost(channelProvider.getHost())
                        .setPort(channelProvider.getPort())
                        .setUsernameAndPassword(channelProvider.getUsername(), channelProvider.getPassword())
                        .setSecurityMode(ConnectionConfiguration.SecurityMode.ifpossible)
                        .setHostnameVerifier(new HostnameVerifier() {
							@Override
							public boolean verify(String hostname, SSLSession session) {
								return true;
							}
                        })
                        .setConnectTimeout(30000)
                        .build();
		connection = new XMPPTCPConnection(config);
		connection.addAsyncStanzaListener(
                this::handleMessage,
                StanzaTypeFilter.MESSAGE
        );
		connection.setReplyTimeout(20000);
		// 连接服务器
        connection.connect();
        // 登录
        connection.login();
        // 自动重连
        ReconnectionManager.getInstanceFor(connection)
                .enableAutomaticReconnection();
	}
	public void stop() throws Exception {
		log.info(channelProvider.getUsername()+"@"+channelProvider.getHost()+ " stop");
		if (connection != null && connection.isConnected()) {
            connection.disconnect();
        }
	}
	/**
     * 主动发送消息
     */
    public void sendMessage(String to, String body) {

        try {
            EntityBareJid jid = JidCreate.entityBareFrom(to);

            Message message = MessageBuilder.buildMessage()
            		.to(jid)
            		.ofType(Message.Type.chat)
            		.setBody(body)
            		.build();
            connection.sendStanza(message);
        } catch (Throwable t) {
            log.info("send message error", t);
        }
    }
	private void handleMessage(Stanza stanza) {
        if (!(stanza instanceof Message)) {
            return;
        }
        Message message = (Message) stanza;
        // 只处理聊天消息
        if (message.getType() != Message.Type.chat) {
            return;
        }
        String from = message.getFrom().toString();
        String to = message.getTo().toString();
        String body = message.getBody();
        if (body == null || body.isEmpty()) {
            return;
        }
        log.info(to+" 收到消息: " + from + " -> " + body);
        
        try {
	        WorkChatContent content=new WorkChatContent();
	        content.setTextContent(body);
	        content.setWorkChatId(this.channelProvider.getWorkChatId());
	        content.setTaskId("0");
	        content.setChannelProviderId(this.channelProvider.getId());
	        content = workChatContentService.addUser(content);
	        log.info("reloy for content "+content.getId());
	        
	        Flux<AgentEvent> stream=workChatContentService.reply(content);
	        stream.blockLast();
	        ThreadUtil.sleep(500);
	        List<WorkChatContent> responses=workChatContentService.findByAnswerWorkChatContentId(content.getId());
	        String returnMessage=responses.stream().map(el->el.getTextContent()).collect(Collectors.joining("\n\n"));
	        if (StringUtils.isBlank(returnMessage)) {
	        	returnMessage="空消息";
	        }
	        log.info(to+" 回复消息: " + from + " <- " + returnMessage);
	        this.sendMessage(from, returnMessage);
        } catch(Throwable t) {
        	log.error("reply error",t);
        }
    }
}