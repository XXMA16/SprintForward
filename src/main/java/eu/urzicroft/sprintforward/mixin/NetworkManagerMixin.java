package eu.urzicroft.sprintforward.mixin;

import eu.urzicroft.sprintforward.SprintForward;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraftforge.fml.common.FMLCommonHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetworkManager.class)
abstract class NetworkManagerMixin {
	@Inject(method = "sendPacket(Lnet/minecraft/network/Packet;)V", at = @At("HEAD"))
	public void onPacketSend(Packet<?> packetIn, CallbackInfo ci) {
		boolean client = FMLCommonHandler.instance().getSide().isClient();
		SprintForward.LOGGER.info((client ? "C -> S" : "S -> C") + ": {}", packetIn.getClass().getSimpleName());
	}

	@Inject(method = "channelRead0", at = @At("HEAD"))
	public void onPacketReceive(ChannelHandlerContext chc, Packet<?> packet, CallbackInfo info) {
		boolean client = FMLCommonHandler.instance().getSide().isClient();
		SprintForward.LOGGER.info((client ? "S -> C" : "C -> S") + ": {}", packet.getClass().getSimpleName());
	}
}
