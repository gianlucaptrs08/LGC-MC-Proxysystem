//Created by Chris Wille at 10.02.2024
package eu.lotusgaming.mc.game.event;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteStreams;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PluginMessageEvent;

import eu.lotusgaming.mc.main.Main;
import eu.lotusgaming.mc.misc.ChatBridgeUtils;
import net.dv8tion.jda.api.JDA;

public class ChatBridgeInfoReceiver {
	
	JDA jda;
	public ChatBridgeInfoReceiver(JDA jda) {
		this.jda = jda;
	}
	
	@Subscribe
	public void onPluginMessage(PluginMessageEvent event) {
		if(event.getIdentifier().equals(Main.DCCB_CHANNEL)) {
			//the message is only for us, the client doesn't need it
			event.setResult(PluginMessageEvent.ForwardResult.handled());
			ByteArrayDataInput input = ByteStreams.newDataInput(event.getData());
			String[] data = input.readUTF().split("-;-");
			String old_long = data[0];
			String message = data[1];
			if(old_long.matches("^[0-9]+$")) {
				long channelId = Long.parseLong(old_long);
				jda.getGuildById(ChatBridgeUtils.public_guild).getTextChannelById(channelId).sendMessage(message).queue();
			}
		}
	}

}

