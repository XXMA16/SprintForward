package eu.urzicroft.sprintforward;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(
        modid = SprintForward.MODID,
        version = SprintForward.VERSION,
        name = SprintForward.NAME,
        dependencies = "required:fermiumbooter",
        acceptableRemoteVersions = "*"
)
public class SprintForward {
    
    public static final String MODID = "sprintforward";
    public static final String VERSION = "1.0.0";
    public static final String NAME = "SprintForward";
    public static final Logger LOGGER = LogManager.getLogger();
	
	@Instance(MODID)
	public static SprintForward instance;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
    }
}
