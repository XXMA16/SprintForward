package eu.urzicroft.sprintforward.packet;

import eu.urzicroft.sprintforward.INetHandlerLoginPluginResponse;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;

public class LoginPluginResponsePacket implements Packet<INetHandlerLoginPluginResponse> {
	private int id;
	private PacketBuffer data;

	public LoginPluginResponsePacket() {
	}

	public LoginPluginResponsePacket(int id, PacketBuffer data) {
		this.id = id;
		this.data = data;
	}

	public void readPacketData(PacketBuffer buf) {
		this.id = buf.readVarInt();
		if (buf.readBoolean()) {
			data = new PacketBuffer(buf.readBytes(buf.readableBytes()));
		} else {
			data = null;
		}
	}

	public void writePacketData(PacketBuffer buf) {
		// don't care, server doesn't do this
	}

	public void processPacket(INetHandlerLoginPluginResponse handler) {
		handler.sf$processPluginResponse(this);
	}

	public int getId() {
		return id;
	}

	public PacketBuffer getData() {
		return data;
	}
}
