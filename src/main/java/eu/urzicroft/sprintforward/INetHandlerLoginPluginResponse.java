package eu.urzicroft.sprintforward;

import eu.urzicroft.sprintforward.packet.LoginPluginResponsePacket;
import net.minecraft.network.INetHandler;

public interface INetHandlerLoginPluginResponse extends INetHandler {
	void sf$processPluginResponse(LoginPluginResponsePacket packetIn);
}
