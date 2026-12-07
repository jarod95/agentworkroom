package com.jarod.agentworkroom.service.agent.channel.xmpp;

import org.jivesoftware.smack.ConnectionConfiguration;
import org.jivesoftware.smack.ReconnectionManager;
import org.jivesoftware.smack.filter.StanzaTypeFilter;
import org.jivesoftware.smack.packet.Message;
import org.jivesoftware.smack.packet.Stanza;
import org.jivesoftware.smack.tcp.XMPPTCPConnection;
import org.jivesoftware.smack.tcp.XMPPTCPConnectionConfiguration;

import com.jarod.agentworkroom.model.ChannelProvider;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class XMPPChannel {
	private ChannelProvider channelProvider = null;
	private XMPPTCPConnection connection = null;
	
	public XMPPChannel(ChannelProvider channelProvider) {
		super();
		this.channelProvider = channelProvider;
	}
	public void start() throws Exception {
		XMPPTCPConnectionConfiguration config =
                XMPPTCPConnectionConfiguration.builder()
                        .setXmppDomain(channelProvider.getHost())
                        .setHost(channelProvider.getHost())
                        .setPort(channelProvider.getPort())
                        .setUsernameAndPassword(channelProvider.getUsername(), channelProvider.getPassword())
                        .setSecurityMode(ConnectionConfiguration.SecurityMode.ifpossible)
                        .build();
		connection = new XMPPTCPConnection(config);
		connection.addAsyncStanzaListener(
                this::handleMessage,
                StanzaTypeFilter.MESSAGE
        );
		// 连接服务器
        connection.connect();
        // 登录
        connection.login();
        // 自动重连
        ReconnectionManager.getInstanceFor(connection)
                .enableAutomaticReconnection();
	}
	public void stop() throws Exception {
		if (connection != null && connection.isConnected()) {
            connection.disconnect();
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

    }
}