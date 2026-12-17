package me.desht.pneumaticcraft.common.util;

import com.google.common.collect.BiMap;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import me.desht.pneumaticcraft.lib.Log;
import net.minecraft.network.codec.StreamCodec;
import org.apache.commons.lang3.Validate;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

public class CodecUtil {
    public static Codec<BitSet> bitSetCodec(int nBits) {
        Validate.isTrue(nBits > 0 && nBits <= 8, "only 1..8 bits supported!");
        return Codec.BYTE.xmap(b -> fromByte(b, nBits), CodecUtil::toByte);
    }

    public static StreamCodec<ByteBuf,BitSet> bitSetStreamCodec(int nBits) {
        Validate.isTrue(nBits > 0 && nBits <= 8, "only 1..8 bits supported!");
        return StreamCodec.of(
                (buf, bitSet) -> buf.writeByte(toByte(bitSet)),
                buf -> fromByte(buf.readByte(), nBits)
        );
    }

    private static BitSet fromByte(byte b, int nBits) {
        BitSet res = new BitSet(nBits);
        for (int i = 0; i < nBits; i++) {
            res.set(i, (b & (1 << i)) != 0);
        }
        return res;
    }

    private static byte toByte(BitSet set) {
        byte[] a = set.toByteArray();
        return a.length == 0 ? 0 : a[0];
    }

    public static <K,T> Codec<MapCodec<? extends T>> simpleDispatchCodec(Codec<K> keyCodec, BiMap<K,MapCodec<? extends T>> map) {
        return keyCodec.comapFlatMap(
                key -> {
                    var x = map.get(key);
                    return x == null ? DataResult.error(() -> "unknown type " + key) : DataResult.success(x);
                },
                mapCodec -> map.inverse().get(mapCodec));
    }

    /**
     * A list codec which never fails to decode: elements which can't be decoded are skipped (with a warning), and
     * anything which isn't a list decodes as an empty list. Encodes like {@link Codec#listOf()}.
     *
     * @param elementCodec the element codec
     * @return a lenient list codec
     */
    public static <T> Codec<List<T>> lenientListOf(Codec<T> elementCodec) {
        Codec<List<T>> strict = elementCodec.listOf();
        return new Codec<>() {
            @Override
            public <O> DataResult<Pair<List<T>, O>> decode(DynamicOps<O> ops, O input) {
                List<T> res = new ArrayList<>();
                ops.getStream(input)
                        .ifError(err -> Log.warning("expected a list, ignoring: {}", err.message()))
                        .ifSuccess(stream -> stream.forEach(element -> elementCodec.parse(ops, element)
                                .ifSuccess(res::add)
                                .ifError(err -> Log.warning("skipping invalid list entry: {}", err.message()))));
                return DataResult.success(Pair.of(res, ops.empty()));
            }

            @Override
            public <O> DataResult<O> encode(List<T> input, DynamicOps<O> ops, O prefix) {
                return strict.encode(input, ops, prefix);
            }

            @Override
            public String toString() {
                return "LenientList[" + elementCodec + "]";
            }
        };
    }

    /**
     * A field which is always encoded, but decodes to the default value if it's missing or can't be decoded.
     *
     * @param codec the field's codec
     * @param name the field name
     * @param defaultValue value to use if the field is missing or invalid
     * @return a map codec for the field
     */
    public static <A> MapCodec<A> lenientFieldOf(Codec<A> codec, String name, A defaultValue) {
        return MapCodec.of(codec.fieldOf(name), codec.lenientOptionalFieldOf(name, defaultValue), () -> "LenientField[" + name + "]");
    }
}
