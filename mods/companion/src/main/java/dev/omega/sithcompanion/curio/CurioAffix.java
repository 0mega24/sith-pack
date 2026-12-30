package dev.omega.sithcompanion.curio;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.adventure.affix.Affix;
import dev.shadowsoffire.apotheosis.adventure.affix.AffixHelper;
import dev.shadowsoffire.apotheosis.adventure.affix.AffixInstance;
import dev.shadowsoffire.apotheosis.adventure.affix.AffixType;
import dev.shadowsoffire.apotheosis.adventure.loot.LootCategory;
import dev.shadowsoffire.apotheosis.adventure.loot.LootRarity;
import dev.shadowsoffire.apotheosis.adventure.socket.gem.bonus.GemBonus;
import dev.shadowsoffire.placebo.codec.PlaceboCodecs;
import dev.shadowsoffire.placebo.util.StepFunction;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

/** An affix for worn curios. The normal Apotheosis tables roll it, from data/sithcompanion/affixes. */
public class CurioAffix extends Affix {
    /** What it changes. The two sets have their own names for the same thing. */
    public enum Effect { STAT, CHEAP, STORE, GAIN, STRONG, REST, EMPTY, FREE, SHARE, BORROW }

    public static final Codec<CurioAffix> CODEC = RecordCodecBuilder.create(i -> i.group(PlaceboCodecs.enumCodec(Effect.class).fieldOf("effect").forGetter(a -> a.effect),
        LootCategory.CODEC.fieldOf("curio").forGetter(a -> a.category), GemBonus.VALUES_CODEC.fieldOf("values").forGetter(a -> a.values)).apply(i, CurioAffix::new));
    private final Effect effect;
    private final LootCategory category;
    private final Map<LootRarity, StepFunction> values;

    CurioAffix(Effect effect, LootCategory category, Map<LootRarity, StepFunction> values) {
        super(effect.ordinal() < Effect.REST.ordinal() ? AffixType.STAT : AffixType.ABILITY);
        this.effect = effect;
        this.category = category;
        this.values = values;
    }

    @Override
    public boolean canApplyTo(ItemStack s, LootCategory c, LootRarity r) {
        if (c != category || !values.containsKey(r)) return false;
        if (!(s.getItem() instanceof CurioItem i)) return s.isEmpty(); // Apotheosis counts them with no item
        return switch (effect) {
            case REST -> i.kind.rest > 0;
            case SHARE -> i.kind.shared();
            case CHEAP, EMPTY, BORROW -> i.kind.cost > 0;
            default -> true;
        };
    }

    @Override
    public MutableComponent getDescription(ItemStack s, LootRarity r, float level) {
        boolean twice = effect == Effect.FREE && s.getItem() instanceof CurioItem i && i.kind.cost == 0; // nothing to save, so it counts double
        return Component.translatable(twice ? "sithcompanion.curio.twice" : "affix." + getId() + ".desc", fmt(values.get(r).get(level)));
    }

    @Override
    public Component getAugmentingText(ItemStack s, LootRarity r, float level) {
        StepFunction f = values.get(r);
        return getDescription(s, r, level).append(valueBounds(Component.literal(fmt(f.get(0))), Component.literal(fmt(f.get(1)))));
    }

    @Override
    public Codec<? extends Affix> getCodec() {
        return CODEC;
    }

    /** The number of this effect on the curio, or 0. */
    static float of(ItemStack s, Effect e) {
        if (!s.hasTag() || !s.getTag().contains(AffixHelper.AFFIX_DATA)) return 0;
        for (AffixInstance a : AffixHelper.getAffixes(s).values()) if (a.affix().get() instanceof CurioAffix c && c.effect == e) return c.values.get(a.rarity().get()).get(a.level());
        return 0;
    }
}
