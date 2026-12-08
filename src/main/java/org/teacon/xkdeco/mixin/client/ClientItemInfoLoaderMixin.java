package org.teacon.xkdeco.mixin.client;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.teacon.xkdeco.block.MimicWallBlock;
import org.teacon.xkdeco.client.model.MimicWallItemModel;
import org.teacon.xkdeco.init.MimicWallsLoader;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.resources.model.ClientItemInfoLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

@Mixin(ClientItemInfoLoader.class)
public abstract class ClientItemInfoLoaderMixin {
	// Mimic walls are registered at runtime, so their item models cannot come from generated assets/xkdeco/items/*.json files.
	// Feed them into the vanilla item model definition map instead, which is otherwise built only from those files.
	@ModifyReturnValue(method = "scheduleLoad", at = @At("RETURN"))
	private static CompletableFuture<ClientItemInfoLoader.LoadedClientInfos> xkdeco$addMimicWallItemModels(
			CompletableFuture<ClientItemInfoLoader.LoadedClientInfos> future) {
		return future.thenApply(infos -> {
			Map<Identifier, ClientItem> contents = new HashMap<>(infos.contents());
			for (MimicWallBlock wall : MimicWallsLoader.mimicWalls()) {
				Identifier id = BuiltInRegistries.ITEM.getKey(wall.asItem());
				ClientItem item = new ClientItem(new MimicWallItemModel.Unbaked(), ClientItem.Properties.DEFAULT);
				contents.putIfAbsent(id, item);
			}
			return new ClientItemInfoLoader.LoadedClientInfos(contents);
		});
	}
}
