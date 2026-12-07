//Created by Gianlucaptrs at 07.12.2026
package eu.lotusgaming.mc.game.command;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;

import eu.lotusgaming.mc.main.LotusController;
import eu.lotusgaming.mc.main.Main;
import eu.lotusgaming.mc.misc.ChatBridgeUtils;
import eu.lotusgaming.mc.misc.Playerdata;
import eu.lotusgaming.mc.misc.Prefix;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;

//replaces the old "@message" staffchat, velocity kicks players on 1.19.1+ if we cancel their chat message
public class StaffchatCommand implements SimpleCommand{
	
	JDA jda;
	public StaffchatCommand(JDA jda) {
		this.jda = jda;
	}

	@Override
	public void execute(Invocation invocation) {
		CommandSource sender = invocation.source();
		String[] args = invocation.arguments();
		if(!(sender instanceof Player)) {
			Main.logger.info("This command is only for ingame usage!");
		}else {
			Player player = (Player) sender;
			LotusController lc = new LotusController();
			if(player.hasPermission("lgc.event.useStaffchat")) {
				String message = String.join(" ", args);
				if(message.isBlank()) {
					player.sendMessage(LotusController.component(lc.getPrefix(Prefix.MAIN) + "§7Usage: /sc <Message>"));
				}else {
					String fancyName = ChatBridgeUtils.translateBCKeyToFancyName(ChatBridgeUtils.getServerName(player));
					sendStaffchat(player, message);
					for(Player all : Main.main.getProxy().getAllPlayers()) {
						if(all.hasPermission("lgc.event.useStaffchat")) {
							all.sendMessage(LotusController.component("§7[§cStaffchat§7] §a" + fancyName + " §7- §6" + player.getUsername() + "§7: " + message));
						}
					}
				}
			}else {
				lc.noPerm(player, "lgc.event.useStaffchat");
			}
		}
	}
	
	void sendStaffchat(Player sender, String message) {
		Guild guild = jda.getGuildById(ChatBridgeUtils.staff_guild);
		TextChannel channel = guild.getTextChannelById(ChatBridgeUtils.staff_chat);
		LotusController lc = new LotusController();
		long timestamp = (System.currentTimeMillis() / 1000);
		String userId = lc.getPlayerData(sender, Playerdata.LotusChangeID);
		String role = lc.getPlayerData(sender, Playerdata.PlayerGroup);
		String server = ChatBridgeUtils.translateBCKeyToFancyName(ChatBridgeUtils.getServerName(sender));
		String res = "**[**" + role + " **|** <t:" + timestamp + ":R> **|** " + server + "**]** " + sender.getUsername() + " (" + userId + "): " + message;
		channel.sendMessage(res).queue();
	}
}
