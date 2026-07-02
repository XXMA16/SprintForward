package eu.urzicroft.sprintforward.mixin;

import com.mojang.authlib.GameProfile;
import eu.urzicroft.sprintforward.VelocityLib;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.login.client.CPacketLoginStart;
import net.minecraft.server.network.NetHandlerLoginServer;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import org.apache.logging.log4j.LogManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import eu.urzicroft.sprintforward.packet.LoginPluginRequestPacket;
import eu.urzicroft.sprintforward.packet.LoginPluginResponsePacket;
import eu.urzicroft.sprintforward.INetHandlerLoginPluginResponse;

import java.net.InetSocketAddress;

import static eu.urzicroft.sprintforward.VelocityLib.PLAYER_INFO_CHANNEL;
import static eu.urzicroft.sprintforward.VelocityLib.PLAYER_INFO_PACKET;

@Mixin(NetHandlerLoginServer.class)
abstract class NetHandlerLoginServerMixin implements INetHandlerLoginPluginResponse {
	@Shadow
	public abstract void disconnect(ITextComponent reason);

	@Shadow
	@Final
	public NetworkManager networkManager;

	@Shadow
	private GameProfile loginGameProfile;

	@Shadow
	public abstract void processLoginStart(CPacketLoginStart packetIn);

	/*
	// TODO: maybe actually implement this
	@Unique
	private final AtomicInteger queryCounter = new AtomicInteger();

	@Shadow
	public abstract void tryAcceptPlayer();

	@Shadow
	@Final
	private MinecraftServer server;

	// fabric
	@Unique
	private boolean firstQueryTick = true;
	@Unique
	private final Collection<Future<?>> waits = new ConcurrentLinkedQueue<>();
	@Unique
	private final Map<Integer, ResourceLocation> channels = new ConcurrentHashMap<>();

	// from fabric
	@Redirect(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/NetHandlerLoginServer;tryAcceptPlayer()V"))
	private void handlePlayerJoin(NetHandlerLoginServer instance) {
		// Do not accept the player, thereby moving into play stage until all login futures being waited on are completed
		if (queryTick()) {
			this.tryAcceptPlayer();
		}
	}
	// from ServerLoginNetworkAddon in fabric
	@Unique
	private boolean queryTick() {
		if (this.firstQueryTick) {
			// Send the compression packet now so clients receive compressed login queries
//			this.sendCompressionPacket();

			// not needed
			// ServerLoginConnectionEvents.QUERY_START.invoker().onLoginStart(this.listener, this.server, this, this.waits::add);
//			networkManager.sendPacket(new LoginPluginRequestPacket(0, PLAYER_INFO_CHANNEL, PLAYER_INFO_PACKET));
//			channels.put(0, PLAYER_INFO_CHANNEL);
			this.firstQueryTick = false;
		}

		AtomicReference<Throwable> error = new AtomicReference<>();
		this.waits.removeIf(future -> {
			if (!future.isDone()) {
				return false;
			}

			try {
				future.get();
			} catch (ExecutionException ex) {
				Throwable caught = ex.getCause();
				error.getAndUpdate(oldEx -> {
					if (oldEx == null) {
						return caught;
					}

					oldEx.addSuppressed(caught);
					return oldEx;
				});
			} catch (InterruptedException | CancellationException ignored) {
				// ignore
			}

			return true;
		});

		return this.channels.isEmpty() && this.waits.isEmpty();
	}
	 */

	// hack early seed
	@Inject(method = "processLoginStart", at = @At(value = "HEAD"), cancellable = true)
	private void earlySend(CPacketLoginStart packetIn, CallbackInfo ci) {
		if (loginGameProfile != null) return; // Already receive profile form velocity.

		networkManager.sendPacket(new LoginPluginRequestPacket(0, PLAYER_INFO_CHANNEL, PLAYER_INFO_PACKET));
		// channels.put(0, PLAYER_INFO_CHANNEL);
		ci.cancel();
	}

	@Override
	public void sf$processPluginResponse(LoginPluginResponsePacket packetIn) {
		// 6/7 of this is from FabricProxy-Lite, the rest is from Fabric API (or would have been if I implemented it)
		// TODO: also implement this (channel stuff, see ServerLoginNetworkAddon from Fabric)
		int id = packetIn.getId();
		PacketBuffer buf = packetIn.getData();
		// channels.remove(id);

		if (buf == null) {
			this.disconnect(new TextComponentString("This server requires you to connect with Velocity."));
			return;
		}

		// waits.add(server.addScheduledTask(() -> {
			try {
				if (!VelocityLib.checkIntegrity(buf)) {
					this.disconnect(new TextComponentString("Unable to verify player details"));
					return;
				}
				VelocityLib.checkVersion(buf);
			} catch (Throwable e) {
				LogManager.getLogger().error("Secret check failed.", e);
				this.disconnect(new TextComponentString("Unable to verify player details"));
				return;
			}

			((ConnectionAccessor) networkManager).setSocketAddress(new InetSocketAddress(VelocityLib.readAddress(buf), ((InetSocketAddress) (networkManager.getRemoteAddress())).getPort()));

			GameProfile profile;
			try {
				profile = VelocityLib.createProfile(buf);
			} catch (Exception e) {
				LogManager.getLogger().error("Profile create failed.", e);
				this.disconnect(new TextComponentString("Unable to read player profile"));
				return;
			}

			loginGameProfile = profile;
			processLoginStart(new CPacketLoginStart(profile));
		// }));
	}
}
