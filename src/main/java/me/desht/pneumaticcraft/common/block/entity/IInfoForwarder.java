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

import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

/**
 * Implement on block entities which need to forward info display and/or interactions to another block entity.
 * Used for auxiliary block entities in a multiblock structure.
 */
public interface IInfoForwarder {
    /**
     * @return the block entity that should be used for information purposes (Waila/TOP etc.) instead of this one.
     */
    @Nullable BlockEntity getInfoBlockEntity();

    /**
     * @return the block entity that should be used for interaction (right-click) purposes instead of this one.
     */
    @Nullable default BlockEntity getInteractedBlockEntity() {
        return getInfoBlockEntity();
    }
}
