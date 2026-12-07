//Created by Chris Wille at 09.02.2024
package eu.lotusgaming.mc.bot.event;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashMap;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.PlayerChatEvent;
import com.velocitypowered.api.proxy.Player;

import eu.lotusgaming.mc.main.LotusController;
import eu.lotusgaming.mc.misc.ChatBridgeUtils;
import eu.lotusgaming.mc.misc.ChatbridgeEnums;
import eu.lotusgaming.mc.misc.MySQL;
import eu.lotusgaming.mc.misc.Playerdata;
import eu.lotusgaming.mc.misc.Prefix;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;

public class ChatBridgeToDiscord {
	
	JDA jda;
	public ChatBridgeToDiscord(JDA jda) {
		this.jda = jda;
	}
	
	//commands don't land in the PlayerChatEvent on velocity, so no isCommand() check needed anymore
	@Subscribe
	public void onPlayerChat(PlayerChatEvent event) {
		Player player = event.getPlayer();
		long channelId = ChatBridgeUtils.translateStringToLong(ChatBridgeUtils.getServerName(player));
		if(channelId == 0) {
			
		}else {
			if(event.getMessage().startsWith("@")) {
				//staffchat moved to /sc, we can't cancel the message here anymore (velocity would kick the player)
				if(player.hasPermission("lgc.event.useStaffchat")) {
					LotusController lc = new LotusController();
					player.sendMessage(LotusController.component(lc.getPrefix(Prefix.System) + "§7The staffchat is now §e/sc <Message>§7, your message was sent to the normal chat!"));
				}
			}else {
				sendChat(player, event.getMessage(), channelId);
			}
		}
	}
	
	void sendChat(Player sender, String message, long channelId) {
		Guild guild = jda.getGuildById(ChatBridgeUtils.public_guild);
		TextChannel channel = guild.getTextChannelById(channelId);
		LotusController lc = new LotusController();
		long timestamp = (System.currentTimeMillis() / 1000);
		HashMap<ChatbridgeEnums, Boolean> map = ChatBridgeUtils.getChatbridgeSettings(sender.getUniqueId());
		//String res = "**[**" + role + " **|** <t:" + timestamp + ":f> **]** " + sender.getUsername() + " (" + userId + "): " + message;
		String klammerAuf = "**[** ";
		String klammerZu = "**]** ";
		String result = "";
		result = klammerAuf;
		if(map.get(ChatbridgeEnums.SHOW_ROLE)) {
			String role = lc.getPlayerData(sender, Playerdata.PlayerGroup);
			result += role + " **|** ";
		}
		if(map.get(ChatbridgeEnums.SHOW_CLAN)) {
			String clan = lc.getPlayerData(sender, Playerdata.Clan);
			clan = LotusController.stripColor(clan);
			result += clan + " **|** ";
		}
		result += "<t:" + timestamp + ":R> " + klammerZu;
		if(map.get(ChatbridgeEnums.SHOW_NICK)) {
			String nick = lc.getPlayerData(sender, Playerdata.Nick);
			if(!nick.equals("none")) {
				result += "(``" + nick + "``) ";
			}
		}
		result += sender.getUsername();
		if(map.get(ChatbridgeEnums.SHOW_ID)) {
			String userId = lc.getPlayerData(sender, Playerdata.LotusChangeID);
			result += " (" + userId + "): ";
		}else {
			result += ": ";
		}
		result += message;
		result = LotusController.stripColor(result);
		channel.sendMessage(result).queue(ra -> {
			saveMessage(ra.getIdLong(), sender.getUniqueId().toString(), message, ChatBridgeUtils.translateBCKeyToFancyName(ChatBridgeUtils.getServerName(sender)));
		});
	}
	
	void saveMessage(long messageId, String uuid, String message, String server) {
		try {
			PreparedStatement ps = MySQL.getConnection().prepareStatement("INSERT INTO mc_chatlog(dc_messageId,mc_message,server,mcuuid,sentAt) VALUES (?,?,?,?,?)");
			ps.setLong(1, messageId);
			ps.setString(2, message);
			ps.setString(3, server);
			ps.setString(4, uuid);
			ps.setLong(5, System.currentTimeMillis());
			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}