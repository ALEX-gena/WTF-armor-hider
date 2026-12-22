package dev.stamp.armorhider.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.stamp.armorhider.ArmorHider;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.locale.Language;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Mod assets are only picked up by Fabric API, which isn't required here.
@Mixin(ClientLanguage.class)
public class ClientLanguageMixin {
	@Inject(
		method = "loadFrom",
		at = @At(value = "INVOKE", target = "Ljava/util/Map;copyOf(Ljava/util/Map;)Ljava/util/Map;")
	)
	private static void addTranslations(ResourceManager resources, List<String> codes, boolean rightToLeft,
			CallbackInfoReturnable<ClientLanguage> cir, @Local Map<String, String> translations) throws IOException {
		Map<String, String> own = new HashMap<>();
		for (String code : codes) {
			try (InputStream in = ArmorHider.class.getResourceAsStream("/assets/wtfarmorhider/lang/" + code + ".json")) {
				if (in != null) {
					Language.loadFromJson(in, own::put);
				}
			}
		}
		own.forEach(translations::putIfAbsent);
	}
}
