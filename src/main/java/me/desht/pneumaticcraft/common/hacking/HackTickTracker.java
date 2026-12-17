package me.desht.pneumaticcraft.common.hacking;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.desht.pneumaticcraft.api.pneumatic_armor.hacking.IHackableBlock;
import me.desht.pneumaticcraft.api.pneumatic_armor.hacking.IHackableEntity;
import me.desht.pneumaticcraft.common.pneumatic_armor.CommonArmorRegistry;
import me.desht.pneumaticcraft.common.util.CodecUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static me.desht.pneumaticcraft.api.PneumaticRegistry.RL;

public class HackTickTracker extends SavedData {
    private static final Codec<IHackableBlock> HACKABLE_BLOCK_CODEC = Identifier.CODEC.comapFlatMap(
            id -> CommonArmorRegistry.getInstance().getHackableBlockForId(id)
                    .map(DataResult::success)
                    .orElseGet(() -> DataResult.error(() -> "unknown hackable block ID '" + id + "'")),
            IHackableBlock::getHackableId
    );

    private record BlockHack(BlockPos pos, IHackableBlock hackable) {
        static final Codec<BlockHack> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                BlockPos.CODEC.fieldOf("pos").forGetter(BlockHack::pos),
                HACKABLE_BLOCK_CODEC.fieldOf("id").forGetter(BlockHack::hackable)
        ).apply(builder, BlockHack::new));
    }

    private static final Codec<HackTickTracker> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            CodecUtil.lenientFieldOf(CodecUtil.lenientListOf(BlockHack.CODEC), "block_hacks", List.of()).forGetter(HackTickTracker::blockHacks)
    ).apply(builder, HackTickTracker::new));

    // Note: only block hacks are serialized to world saved data
    // Entity hacks are saved on the entity via CapabilityHacking
    private static final SavedDataType<HackTickTracker> TYPE = new SavedDataType<>(RL("block_hacks"),
            HackTickTracker::new, CODEC);

    private static final HackTickTracker clientInstance = new HackTickTracker();

    private final Map<BlockPos, IHackableBlock> hackedBlocks = new HashMap<>();
    private final Set<Entity> hackedEntities = new HashSet<>();

    private HackTickTracker() {
    }

    private HackTickTracker(List<BlockHack> blockHacks) {
        blockHacks.forEach(hack -> hackedBlocks.put(hack.pos(), hack.hackable()));
    }

    public static HackTickTracker getInstance(Level level) {
        return level instanceof ServerLevel s ?
                s.getDataStorage().computeIfAbsent(TYPE) :
                clientInstance;
    }

    private List<BlockHack> blockHacks() {
        return hackedBlocks.entrySet().stream().map(e -> new BlockHack(e.getKey(), e.getValue())).toList();
    }

    void tick(Level world) {
        if (hackedBlocks.entrySet().removeIf(entry -> !entry.getValue().afterHackTick(world, entry.getKey()))) {
            setDirty();
        }

        // IHacking#tick() will remove any no-longer-applicable hacks from the entity
        hackedEntities.forEach(entity -> HackManager.getActiveHacks(entity).ifPresent(hacking -> {
            if (entity.isAlive() && !hacking.getCurrentHacks().isEmpty()) hacking.tick(entity);
        }));
        // Remove the entity from the tracker if it has no more applicable hacks
        hackedEntities.removeIf(e -> !e.isAlive() ||
                HackManager.getActiveHacks(e).map(hacking -> hacking.getCurrentHacks().isEmpty()).orElse(true)
        );
    }

    public void trackBlock(BlockPos pos, IHackableBlock iHackable) {
        hackedBlocks.put(pos, iHackable);
        setDirty();
    }

    public void trackEntity(Entity entity, IHackableEntity<?> iHackable) {
        HackManager.getActiveHacks(entity).ifPresent(hacking -> {
            hacking.addHackable(iHackable);
            hackedEntities.add(entity);
        });
    }

    public boolean isEntityTracked(Entity entity) {
        return hackedEntities.contains(entity);
    }
}
