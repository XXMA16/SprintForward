package eu.urzicroft.sprintforward.mixin;

import eu.urzicroft.sprintforward.packet.LoginPluginResponsePacket;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.EnumPacketDirection;
import net.minecraft.network.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import eu.urzicroft.sprintforward.packet.LoginPluginRequestPacket;

@Mixin(value = EnumConnectionState.class, priority = 120)
abstract class EnumConnectionState_RegisterPacketsMixin {
	@Shadow
	protected abstract EnumConnectionState registerPacket(EnumPacketDirection direction, Class<? extends Packet<?>> packetClass);

	@Mixin(targets = "net/minecraft/network/EnumConnectionState$4")
	abstract static class Login extends EnumConnectionState_RegisterPacketsMixin {
		@Inject(method = "<init>",
				at = @At(
						value = "CONSTANT",
						args = "classValue=net/minecraft/network/login/client/CPacketLoginStart",
						unsafe = true)
		)
		private void registerLoginPluginRequestPacket(CallbackInfo ci) {
			this.registerPacket(EnumPacketDirection.CLIENTBOUND, LoginPluginRequestPacket.class);
		}

		@Inject(method = "<init>", at = @At("TAIL"))
		private void registerLoginPluginResponsePacket(CallbackInfo ci) {
			this.registerPacket(EnumPacketDirection.SERVERBOUND, LoginPluginResponsePacket.class);
		}
	}
}
