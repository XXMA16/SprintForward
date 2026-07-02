package eu.urzicroft.sprintforward;

import java.util.Map;

import com.llamalad7.mixinextras.MixinExtrasBootstrap;
import fermiumbooter.FermiumRegistryAPI;
import org.spongepowered.asm.launch.MixinBootstrap;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;

@IFMLLoadingPlugin.Name("SprintForward")
@IFMLLoadingPlugin.MCVersion("1.12.2")
@IFMLLoadingPlugin.SortingIndex(-5000)
public class SprintForwardPlugin implements IFMLLoadingPlugin {
	
	public SprintForwardPlugin() {
		MixinBootstrap.init();
		MixinExtrasBootstrap.init();
		FermiumRegistryAPI.enqueueMixin(false, "mixins.sprintforward.early.json");
	}

	@Override
	public String[] getASMTransformerClass() {
		return new String[0];
	}
	
	@Override
	public String getModContainerClass() {
		return null;
	}
	
	@Override
	public String getSetupClass() {
		return null;
	}
	
	@Override
	public void injectData(Map<String, Object> data) { }
	
	@Override
	public String getAccessTransformerClass() {
		return null;
	}
}