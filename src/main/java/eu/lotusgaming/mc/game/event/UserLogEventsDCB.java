//Created by Chris Wille at 10.02.2024
package eu.lotusgaming.mc.game.event;

import java.util.HashMap;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.player.ServerConnectedEvent;

import eu.lotusgaming.mc.misc.ChatBridgeUtils;
import eu.lotusgaming.mc.misc.ChatbridgeEnums;
import net.dv8tion.jda.api.JDA;

public class UserLogEventsDCB {
	
	JDA jda;
	public UserLogEventsDCB(JDA jda) {
		this.jda = jda;
	}
	
	
	
	@Subscribe
	public void onServerSwitch(ServerConnectedEvent event) {
		String server_old = "";
		String playername = event.getPlayer().getUsername();
		if(event.getPreviousServer().isPresent()) {
			server_old = event.getPreviousServer().get().getServerInfo().getName();
		}
		HashMap<ChatbridgeEnums, Boolean> map = ChatBridgeUtils.getChatbridgeSettings(event.getPlayer().getUniqueId());
		String server_new = event.getServer().getServerInfo().getName();
		if(server_old.isBlank()) {
			if(map.get(ChatbridgeEnums.SHOW_JOIN)) {
				jda.getGuildById(ChatBridgeUtils.public_guild).getTextChannelById(ChatBridgeUtils.translateStringToLong(server_new)).sendMessage("**" + playername + "** has joined the server.").queue();
			}
		}else {
			if(map.get(ChatbridgeEnums.SHOW_SERVERCHANGE)) {
				jda.getGuildById(ChatBridgeUtils.public_guild).getTextChannelById(ChatBridgeUtils.translateStringToLong(server_old)).sendMessage("**" + playername + "** switched to **" + ChatBridgeUtils.translateBCKeyToFancyName(server_new) + "**").queue();
				jda.getGuildById(ChatBridgeUtils.public_guild).getTextChannelById(ChatBridgeUtils.translateStringToLong(server_new)).sendMessage("**" + playername + "** switched from **" + ChatBridgeUtils.translateBCKeyToFancyName(server_old) + "**").queue();
			}
		}
	}
	
	@Subscribe
	public void onPlayerDisconnect(DisconnectEvent event) {
		String playername = event.getPlayer().getUsername();
		String server = "";
		HashMap<ChatbridgeEnums, Boolean> map = ChatBridgeUtils.getChatbridgeSettings(event.getPlayer().getUniqueId());
		if(event.getPlayer().getCurrentServer().isPresent()) {
			server = ChatBridgeUtils.getServerName(event.getPlayer());
			if(map.get(ChatbridgeEnums.SHOW_QUIT)) {
				jda.getGuildById(ChatBridgeUtils.public_guild).getTextChannelById(ChatBridgeUtils.translateStringToLong(server)).sendMessage("**" + playername + "** has left the server.").queue();
			}
		}
	}
}