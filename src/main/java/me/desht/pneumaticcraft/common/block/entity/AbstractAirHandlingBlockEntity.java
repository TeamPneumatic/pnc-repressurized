/*
 * This file is part of pnc-repressurized.
 *
 *     pnc-repressurized is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     pnc-repressurized is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with pnc-repressurized.  If not, see <https://www.gnu.org/licenses/>.
 */

package me.desht.pneumaticcraft.common.block.entity;

import me.desht.pneumaticcraft.api.PNCCapabilities;
import me.desht.pneumaticcraft.api.PneumaticRegistry;
import me.desht.pneumaticcraft.api.lib.NBTKeys;
import me.desht.pneumaticcraft.api.pressure.PressureTier;
import me.desht.pneumaticcraft.api.tileentity.IAirHandlerMachine;
import me.desht.pneumaticcraft.common.network.GuiSynced;
import me.desht.pneumaticcraft.common.thirdparty.computer_common.LuaConstant;
import me.desht.pneumaticcraft.common.thirdparty.computer_common.LuaMethod;
import me.desht.pneumaticcraft.common.thirdparty.computer_common.LuaMethodRegistry;
import me.desht.pneumaticcraft.common.upgrades.ModUpgrades;
import me.desht.pneumaticcraft.common.util.DirectionUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Base class for all PNC tile entities which handle air. Provides one default air handler; machines with multiple
 * air handlers can add extra handlers in their subclass.
 */
public abstract class AbstractAirHandlingBlockEntity extends AbstractTickingBlockEntity {
    @GuiSynced
    protected final IAirHandlerMachine airHandler;
    private final Map<IAirHandlerMachine, EnumSet<Direction>> airHandlerMap = new IdentityHashMap<>();

    public AbstractAirHandlingBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, PressureTier pressureTier, int volume, int upgradeSlots) {
        super(type, pos, state, upgradeSlots);

        this.airHandler = PneumaticRegistry.getInstance().getAirHandlerMachineFactory().createAirHandler(pressureTier, volume);
    }

    /**
     * Get the air handler on the given side of the block. Override in subclasses for blocks with more than one air
     * handler.
     *
     * @param side the side to query
     * @return the air handler on the given side
     */
    @Nullable
    public IAirHandlerMachine getAirHandler(Direction side) {
        return side == null || canConnectPneumatic(side) ? airHandler : null;
    }

    /**
     * Checks if the given side of this BE can be pneumatically connected to.
     *
     * @param side the side to check
     * @return true if connectable, false otherwise
     */
    public boolean canConnectPneumatic(Direction side) {
        return true;
    }

    @Override
    public void handleUpdateTag(ValueInput input) {
        super.handleUpdateTag(input);

        initializeHullAirHandlers();
    }

    @Override
    public void onLoad() {
        // call this before super so handlers are init'd and things like volume/security upgrades apply properly
        initializeHullAirHandlers();

        super.onLoad();
    }

    @Override
    public void tickCommonPre() {
        super.tickCommonPre();

        // note: needs to tick client-side too (for handling leak particles & sounds)
        airHandlerMap.keySet().forEach(handler -> handler.tick(this));
    }

    @Override
    public void onUpgradesChanged() {
        super.onUpgradesChanged();

        airHandlerMap.keySet().forEach(h -> {
            h.setVolumeUpgrades(getUpgrades(ModUpgrades.VOLUME.get()));
            handleSecurityUpgrade(h);
        });
    }

    private void handleSecurityUpgrade(IAirHandlerMachine handler) {
        if (!level.isClientSide()) {
            if (getUpgrades(ModUpgrades.SECURITY.get()) > 0) {
                handler.enableSafetyVenting(p -> p > getDangerPressure(), Direction.UP);
            } else {
                handler.disableSafetyVenting();
            }
        }
    }

    @Override
    public void onBlockRotated() {
        super.onBlockRotated();

        initializeHullAirHandlers();

        airHandlerMap.keySet().forEach(h -> h.setSideLeaking(null));

        level.updateNeighborsAt(getBlockPos(), getBlockState().getBlock());
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store(NBTKeys.NBT_AIR_HANDLER, ExtraCodecs.NBT, airHandler.serializeNBT());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);

        airHandler.deserializeNBT(input.read(NBTKeys.NBT_AIR_HANDLER, CompoundTag.CODEC).orElseGet(CompoundTag::new));
    }

    public void initializeHullAirHandlers() {
        invalidateCapabilities();

        airHandlerMap.clear();
        for (Direction side : DirectionUtil.VALUES) {
            IAirHandlerMachine h = getAirHandler(side);
            if (h != null) {
                airHandlerMap.computeIfAbsent(h, k -> EnumSet.noneOf(Direction.class)).add(side);
            }
        }

        airHandlerMap.forEach(IAirHandlerMachine::setConnectableFaces);
    }

    // called clientside when a PacketUpdatePressureBlock is received
    // this ensures the BE can tick this air handler for air leak sound and particle purposes
    public void initializeHullAirHandlerClient(Direction dir, IAirHandlerMachine handler) {
        airHandlerMap.clear();
        EnumSet<Direction> l = EnumSet.of(dir);
        airHandlerMap.put(handler, l);
        handler.setConnectableFaces(l);
    }

    @Override
    public void onNeighborBlockUpdate() {
        super.onNeighborBlockUpdate();

        initializeHullAirHandlers();
    }

    @Override
    public void writeToPacket(ValueOutput output) {
        super.writeToPacket(output);
        output.store(NBTKeys.NBT_AIR_HANDLER, ExtraCodecs.NBT, airHandler.serializeNBT());
    }

    @Override
    public void readFromPacket(ValueInput input) {
        super.readFromPacket(input);
        airHandler.deserializeNBT(input.read(NBTKeys.NBT_AIR_HANDLER, CompoundTag.CODEC).orElseGet(CompoundTag::new));
    }

    @Override
    public void addLuaMethods(LuaMethodRegistry registry) {
        super.addLuaMethods(registry);

        registry.registerLuaMethod(new LuaMethod("getPressure") {
            @Override
            public Object[] call(Object[] args) {
                requireArgs(args, 0, 1, "face (down/up/north/south/west/east)");
                if (args.length == 0) {
                    return new Object[]{airHandler.getPressure()};
                } else {
                    IAirHandlerMachine handler = level.getCapability(PNCCapabilities.AIR_HANDLER_MACHINE, getBlockPos(), getDirForString((String) args[0]));
                    return new Object[]{handler == null ? 0f : handler.getPressure()};
                }
            }
        });

        if (this instanceof final IMinWorkingPressure mwp) {
            registry.registerLuaMethod(new LuaMethod("getMinWorkingPressure") {
                @Override
                public Object[] call(Object[] args) {
                    requireNoArgs(args);
                    return new Object[]{mwp.getMinWorkingPressure()};
                }
            });
        }

        registry.registerLuaMethod(new LuaConstant("getDangerPressure", getDangerPressure()));
        registry.registerLuaMethod(new LuaConstant("getCriticalPressure", getCriticalPressure()));
        registry.registerLuaMethod(new LuaConstant("getDefaultVolume", getDefaultVolume()));
    }

    public float getPressure() {
        return airHandler.getPressure();
    }

    public float getDangerPressure() {
        return airHandler.getDangerPressure();
    }

    public float getCriticalPressure() {
        return airHandler.getCriticalPressure();
    }

    public void addAir(int air) {
        airHandler.addAir(air);
    }

    public int getDefaultVolume() {
        return airHandler.getBaseVolume();
    }

    public boolean hasNoConnectedAirHandlers() {
        return airHandler.getConnectedAirHandlers(this).isEmpty();
    }
}
