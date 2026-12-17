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

package me.desht.pneumaticcraft.common.heat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.desht.pneumaticcraft.common.util.CodecUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static me.desht.pneumaticcraft.api.PneumaticRegistry.RL;

public class HeatExtractionTracker extends SavedData {
    private record Entry(BlockPos pos, double heat) {
        static final Codec<Entry> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                BlockPos.CODEC.fieldOf("pos").forGetter(Entry::pos),
                CodecUtil.lenientFieldOf(Codec.DOUBLE, "heat", 0.0).forGetter(Entry::heat)
        ).apply(builder, Entry::new));
    }

    private static final Codec<HeatExtractionTracker> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            CodecUtil.lenientFieldOf(CodecUtil.lenientListOf(Entry.CODEC), "extracted", List.of()).forGetter(HeatExtractionTracker::entries)
    ).apply(builder, HeatExtractionTracker::new));

    private static final SavedDataType<HeatExtractionTracker> TYPE = new SavedDataType<>(RL("heat_extraction"),
            HeatExtractionTracker::new, CODEC);

    private final Map<BlockPos, Double> extracted = new HashMap<>();

    private HeatExtractionTracker() {
    }

    private HeatExtractionTracker(List<Entry> entries) {
        entries.forEach(entry -> extracted.put(entry.pos(), entry.heat()));
    }

    public static HeatExtractionTracker getInstance(Level world) {
        return ((ServerLevel) world).getDataStorage().computeIfAbsent(TYPE);
    }

    public double getHeatExtracted(BlockPos pos) {
        return extracted.getOrDefault(pos, 0.0);
    }

    public void extractHeat(BlockPos pos, double heat) {
        double newAmount = getHeatExtracted(pos) + heat;
        if (Math.abs(newAmount) < 0.000001) {
            extracted.remove(pos);
        } else {
            extracted.put(pos, newAmount);
        }
        setDirty();
    }

    private List<Entry> entries() {
        return extracted.entrySet().stream().map(e -> new Entry(e.getKey(), e.getValue())).toList();
    }
}
