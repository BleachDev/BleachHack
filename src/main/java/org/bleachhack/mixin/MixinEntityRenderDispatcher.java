package org.bleachhack.mixin;

import java.util.Map;
import java.util.WeakHashMap;

import org.bleachhack.BleachHack;
import org.bleachhack.event.events.EventEntityRender;
import org.bleachhack.util.shader.ColorVertexConsumerProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;

@Mixin(EntityRenderDispatcher.class)
public class MixinEntityRenderDispatcher {

	@Unique
	private static final Map<EntityRenderState, Entity> BLEACH_STATES = new WeakHashMap<>();

	@Unique
	private static final ColorVertexConsumerProvider BLEACH_COLOR = new ColorVertexConsumerProvider();

	@Inject(method = "extractEntity", at = @At("RETURN"))
	private void extractEntity_return(Entity entity, float partialTicks, CallbackInfoReturnable<EntityRenderState> cir) {
		EntityRenderState state = cir.getReturnValue();

		if (state != null) {
			BLEACH_STATES.put(state, entity);
		}
	}

	@ModifyVariable(method = "submit", at = @At("HEAD"), argsOnly = true)
	private SubmitNodeCollector submit_collector(SubmitNodeCollector collector, EntityRenderState state, CameraRenderState camera,
			double x, double y, double z, PoseStack poseStack) {
		Entity entity = BLEACH_STATES.get(state);

		if (entity == null) {
			return collector;
		}

		EventEntityRender.Single.Pre event = new EventEntityRender.Single.Pre(entity, poseStack, collector);
		BleachHack.eventBus.post(event);

		return event.isCancelled() ? BLEACH_COLOR.nop(collector) : event.getCollector();
	}
}
