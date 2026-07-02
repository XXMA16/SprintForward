package eu.urzicroft.sprintforward.packet;

import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.login.INetHandlerLoginClient;
import net.minecraft.util.ResourceLocation;

public class LoginPluginRequestPacket implements Packet<INetHandlerLoginClient> {
	private int id;
	private ResourceLocation channel;
	private PacketBuffer data;

	public LoginPluginRequestPacket() {
	}

	public LoginPluginRequestPacket(int id, ResourceLocation channel, PacketBuffer data) {
		this.id = id;
		this.channel = channel;
		this.data = data;
	}

	public void readPacketData(PacketBuffer buf) {
		// don't care, not the client
	}

	public void writePacketData(PacketBuffer buf) {
		buf.writeVarInt(this.id);
		buf.writeResourceLocation(this.channel);
		buf.writeBytes(this.data, this.data.readerIndex(), this.data.readableBytes());
	}

	public void processPacket(INetHandlerLoginClient handler) {
		// again, not the client, don't care
	}
}
