//Created by Chris Wille at 09.02.2024
package eu.lotusgaming.mc.game.command;

import java.util.Optional;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.server.RegisteredServer;

import eu.lotusgaming.mc.main.LotusController;
import eu.lotusgaming.mc.main.Main;
import eu.lotusgaming.mc.misc.ChatBridgeUtils;
import eu.lotusgaming.mc.misc.Prefix;

public class HubCommand implements SimpleCommand{

	@Override
	public void execute(Invocation invocation) {
		CommandSource sender = invocation.source();
		if(!(sender instanceof Player)) {
			Main.logger.info("This command is only for ingame usage!");
		}else {
			Player player = (Player) sender;
			LotusController lc = new LotusController();
			if(ChatBridgeUtils.getServerName(player).equalsIgnoreCase("lobby")) {
				player.sendMessage(LotusController.component(lc.getPrefix(Prefix.MAIN) + "§yYou're already on the lobby server."));
			}else {
				Optional<RegisteredServer> lobby = Main.main.getProxy().getServer("lobby");
				if(lobby.isPresent()) {
					player.sendMessage(LotusController.component(lc.getPrefix(Prefix.MAIN) + "§aSending to the lobby server..."));
					player.createConnectionRequest(lobby.get()).fireAndForget();
				}else {
					Main.logger.error("There is no server called 'lobby' in the velocity.toml!");
				}
			}
		}
	}
}
