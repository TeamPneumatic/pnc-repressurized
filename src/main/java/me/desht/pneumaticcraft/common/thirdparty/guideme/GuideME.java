package me.desht.pneumaticcraft.common.thirdparty.guideme;

import me.desht.pneumaticcraft.common.thirdparty.IDocsProvider;
import me.desht.pneumaticcraft.common.thirdparty.IThirdParty;
import net.neoforged.bus.api.IEventBus;

import static me.desht.pneumaticcraft.api.PneumaticRegistry.RL;

public class GuideME implements IThirdParty, IDocsProvider {
    @Override
    public void showDocsPage(String path) {
        GuideMEAccess.openPage(RL(path));
    }
}
