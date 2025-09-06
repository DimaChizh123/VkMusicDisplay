package com.chizh.vkmusicdisplay;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.Identifier;
import io.github.cdimascio.dotenv.Dotenv;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class VkMusicDisplayClient implements ClientModInitializer {

	private static String currentTrack = "";

	@Override
	public void onInitializeClient() {
		HudElementRegistry.addLast(Identifier.of("vkmusicdisplay", "vk_music"), (context, tickCounter) -> {
			context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, Text.literal(currentTrack), 2, 2, Colors.WHITE);
		});

		new Thread(this::musicUpdateLoop, "VK-Music-Updater").start();
	}

	private void musicUpdateLoop() {
		while (true) {
			try {
				String newTrack = fetchCurrentVkTrack();
				if (newTrack != null && !newTrack.isBlank()) {
					currentTrack = newTrack;
				} else {
					currentTrack = "";
				}
			} catch (Exception e) {
				currentTrack = "";
				e.printStackTrace();
			}

			try {
				Thread.sleep(1500);
			} catch (InterruptedException ignored) {}
		}
	}

	private String fetchCurrentVkTrack() throws Exception {
		Dotenv dotenv = Dotenv.load();
		String token = dotenv.get("TOKEN");
		String version = "5.199";

		String url = String.format("https://api.vk.ru/method/status.get?access_token=%s&v=%s", token, version);

		HttpClient client = HttpClient.newHttpClient();
		HttpRequest request = HttpRequest.newBuilder().uri(new URI(url)).build();
		String response = client.send(request, HttpResponse.BodyHandlers.ofString()).body();

		int index = response.indexOf("\"text\":\"");
		int audioIndex = response.indexOf("\"audio\"");
		if (index == -1 || audioIndex == -1) return null;

		String raw = response.substring(index + 8, response.indexOf("\"", index + 8));
		return raw.replace("—", "-").trim();
	}
}