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

package me.desht.pneumaticcraft.common.block.entity.elevator;

import me.desht.pneumaticcraft.common.block.ElevatorCallerBlock;
import me.desht.pneumaticcraft.common.block.entity.AbstractTickingBlockEntity;
import me.desht.pneumaticcraft.common.block.entity.CamouflageableBlockEntity;
import me.desht.pneumaticcraft.common.block.entity.IRedstoneControl;
import me.desht.pneumaticcraft.common.block.entity.RedstoneController;
import me.desht.pneumaticcraft.common.registry.ModBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.Nullable;

public class ElevatorCallerBlockEntity extends AbstractTickingBlockEntity implements CamouflageableBlockEntity, IRedstoneControl<ElevatorCallerBlockEntity> {
    private ElevatorButton[] floors = new ElevatorButton[0];
    private int thisFloor;
    private boolean emittingRedstone;
    private boolean shouldUpdateNeighbors;
    private int elevatorButtonRefreshDelay = -1;
    private BlockState camoState;
    private final RedstoneController<ElevatorCallerBlockEntity> rsController = new RedstoneController<>(this);

    public ElevatorCallerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.ELEVATOR_CALLER.get(), pos, state);
    }

    public void setEmittingRedstone(boolean emittingRedstone) {
        if (emittingRedstone != this.emittingRedstone) {
            this.emittingRedstone = emittingRedstone;
            shouldUpdateNeighbors = true;
        }
    }

    @Override
    public boolean hasItemCapability() {
        return false;
    }

    @Override
    public void tickCommonPre() {
        super.tickCommonPre();

        if (elevatorButtonRefreshDelay >= 0 && elevatorButtonRefreshDelay-- == 0) {
            ElevatorCallerBlock.updateElevatorButtons(nonNullLevel(), worldPosition);
        }
        if (shouldUpdateNeighbors) {
            updateNeighbours();
            shouldUpdateNeighbors = false;
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();

        if (getLevel() != null && !getLevel().isClientSide()) {
            elevatorButtonRefreshDelay = 4;
        }
    }

    public boolean getEmittingRedstone() {
        return emittingRedstone;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        emittingRedstone = input.getBooleanOr("emittingRedstone", false);
        thisFloor = input.getIntOr("thisFloor", 0);
        shouldUpdateNeighbors = input.getBooleanOr("shouldUpdateNeighbors", false);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putBoolean("emittingRedstone", emittingRedstone);
        output.putInt("thisFloor", thisFloor);
        output.putBoolean("shouldUpdateNeighbors", shouldUpdateNeighbors);
    }

    @Override
    public void readFromPacket(ValueInput input) {
        super.readFromPacket(input);
        int floorAmount = input.getIntOr("floors", 0);
        floors = new ElevatorButton[floorAmount];
        for (int i = 0; i < floorAmount; i++) {
            floors[i] = new ElevatorButton(input.childOrEmpty("floor" + i));
        }
        camoState = CamouflageableBlockEntity.readCamo(input);
    }

    @Override
    public void writeToPacket(ValueOutput output) {
        super.writeToPacket(output);
        output.putInt("floors", floors.length);
        for (ElevatorButton floor : floors) {
            floor.save(output.child("floor" + floor.floorNumber));
        }
        CamouflageableBlockEntity.writeCamo(output, camoState);
    }

    @Override
    public void onNeighborBlockUpdate() {
        boolean wasPowered = getRedstoneController().getCurrentRedstonePower() > 0;
        super.onNeighborBlockUpdate();
        if (getRedstoneController().getCurrentRedstonePower() > 0 && !wasPowered) {
            ElevatorCallerBlock.setSurroundingElevators(getLevel(), getBlockPos(), thisFloor);
        }
    }

    @Override
    public ResourceHandler<ItemResource> getItemHandler(@Nullable Direction dir) {
        return null;
    }

    void setFloors(ElevatorButton[] floors, int thisFloorLevel) {
        this.floors = floors;
        thisFloor = thisFloorLevel;
        sendDescriptionPacket();
    }

    public ElevatorButton[] getFloors() {
        return floors;
    }

    @Override
    public BlockState getCamouflage() {
        return camoState;
    }

    @Override
    public void setCamouflage(BlockState state) {
        camoState = state;
        CamouflageableBlockEntity.onCamouflageChanged(this);
    }

    @Override
    public RedstoneController<ElevatorCallerBlockEntity> getRedstoneController() {
        return rsController;
    }

    public static class ElevatorButton {
        public final float posX, posY, width, height;
        public final int floorNumber;
        public final int floorHeight;
        public float red, green, blue;
        public String buttonText;

        ElevatorButton(float posX, float posY, float width, float height, int floorNumber, int floorHeight) {
            this.posX = posX;
            this.posY = posY;
            this.width = width;
            this.height = height;
            this.floorNumber = floorNumber;
            this.floorHeight = floorHeight;
            this.buttonText = floorNumber + 1 + "";
        }

        ElevatorButton(ValueInput input) {
            this.posX = input.getFloatOr("posX", 0f);
            this.posY = input.getFloatOr("posY", 0f);
            this.width = input.getFloatOr("width", 0f);
            this.height = input.getFloatOr("height", 0f);
            this.buttonText = input.getStringOr("buttonText", "");
            this.floorNumber = input.getIntOr("floorNumber", 0);
            this.floorHeight = input.getIntOr("floorHeight", 0);
            this.red = input.getFloatOr("red", 0f);
            this.green = input.getFloatOr("green", 0f);
            this.blue = input.getFloatOr("blue", 0f);
        }

        void setColor(float red, float green, float blue) {
            this.red = red;
            this.green = green;
            this.blue = blue;
        }

        public void save(ValueOutput output) {
            output.putFloat("posX", posX);
            output.putFloat("posY", posY);
            output.putFloat("width", width);
            output.putFloat("height", height);
            output.putString("buttonText", buttonText);
            output.putInt("floorNumber", floorNumber);
            output.putInt("floorHeight", floorHeight);
            output.putFloat("red", red);
            output.putFloat("green", green);
            output.putFloat("blue", blue);
        }
    }
}
