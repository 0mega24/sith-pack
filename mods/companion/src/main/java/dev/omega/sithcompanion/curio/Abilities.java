package dev.omega.sithcompanion.curio;

import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.Force;
import dev.omega.sithcompanion.HighFive;
import dev.omega.sithcompanion.compat.CurioMods;
import dev.shadowsoffire.apotheosis.adventure.affix.AffixRegistry;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.simple.SimpleChannel;

/** The start of the worn curios, and the one thing the client has to ask for. */
public final class Abilities {
    private record Sort() {}

    public static void register(SimpleChannel net) {
        net.registerMessage(7, Sort.class, (m, b) -> {}, b -> new Sort(), (m, c) -> Force.on(c, () -> Tech.sort(c.get().getSender())));
    }

    public static void askSort() {
        HighFive.net().sendToServer(new Sort());
    }

    public static void setup() {
        AffixRegistry.INSTANCE.registerCodec(Companion.id("curio"), CurioAffix.CODEC);
        CurioMods.setup(Companion.CURIOS.get(Kind.RESTOCK).get(), p -> Math.round(Worn.look(p, Kind.ECHO)), Abilities::spell);
    }

    /** every 0: how many spells since the last free one. Else one more was cast. */
    private static int spell(Player p, int every) {
        Worn.State s = Worn.state(p);
        if (every > 0 && ++s.spells >= every) s.spells = 0;
        else if (every > 0 && p.getRandom().nextFloat() * 100 < CurioAffix.of(Worn.stack(p, Kind.ECHO), CurioAffix.Effect.FREE)) s.spells++;
        return s.spells;
    }

    /** For the client: the number of an ability. */
    public static float look(Player p, Kind k) {
        return Worn.look(p, k);
    }

    private Abilities() {}
}
