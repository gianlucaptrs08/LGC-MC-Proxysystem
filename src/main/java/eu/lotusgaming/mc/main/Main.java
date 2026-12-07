package eu.lotusgaming.mc.main;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.concurrent.TimeUnit;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import org.slf4j.Logger;

import eu.lotusgaming.mc.misc.MySQL;
import eu.lotusgaming.mc.misc.Serverupdater;

@Plugin(id = "lgc_proxysystem", name = "LGC_Proxysystem", version = "1.2.1.4s", authors = {"MauriceLPs"})
public class Main {

	public static Main main;
	public static Logger logger;
	public static String consoleSend = "§cPlease execute this command inGame!";
	public static final MinecraftChannelIdentifier DCCB_CHANNEL = MinecraftChannelIdentifier.from("lgc:dccb");
	//for verification
	public static HashMap<String, String> hashName = new HashMap<>();
	public static HashMap<String, Long> hashId = new HashMap<>();

	private final ProxyServer proxy;

	@Inject
	public Main(ProxyServer proxy, Logger logger) {
		this.proxy = proxy;
		Main.logger = logger;
	}

	@Subscribe
	public void onEnable(ProxyInitializeEvent event) {
		main = this;
		getProxy().getChannelRegistrar().register(DCCB_CHANNEL);

		LotusManager lm = new LotusManager();
		lm.preInit();
		lm.init();
		lm.postInit();
		Serverupdater.setOnlineStatus(true);
		restartScheduler();
	}

	@Subscribe
	public void onDisable(ProxyShutdownEvent event) {
		Serverupdater.setOnlineStatus(false);
		MySQL.disconnect();
		main = null;
	}

	public ProxyServer getProxy() {
		return proxy;
	}

	private void restartScheduler() {
		getProxy().getScheduler().buildTask(this, () -> {
			String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
			if(time.matches("03:00:02")) {
				getProxy().shutdown();
			}
		}).repeat(1, TimeUnit.SECONDS).schedule();
	}

}
