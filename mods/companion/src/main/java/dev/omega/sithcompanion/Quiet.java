package dev.omega.sithcompanion;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.minecraftforge.fml.loading.FMLPaths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.filter.AbstractFilter;
import org.apache.logging.log4j.core.filter.AbstractFilterable;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Keeps known harmless log lines out of latest.log and the console, so a real error stands out. debug.log keeps
 * every line. The patterns are in config/sithcompanion-quiet.txt; without that file nothing is hidden. It is a
 * mixin plugin because most of the noise comes before the first mod class loads.
 */
public final class Quiet implements IMixinConfigPlugin {
    private static final Logger LOG = LogManager.getLogger("Sith Companion");
    private static final AtomicInteger HIDDEN = new AtomicInteger();

    @Override
    public void onLoad(String mixinPackage) {
        Path file = FMLPaths.CONFIGDIR.get().resolve("sithcompanion-quiet.txt");
        if (!Files.exists(file)) return;
        try {
            Pattern known = compile(Files.readAllLines(file));
            if (known == null) return;
            LoggerContext context = (LoggerContext) LogManager.getContext(false);
            context.getConfiguration().getAppenders().forEach((name, appender) -> {
                if (!name.equals("DebugFile") && appender instanceof AbstractFilterable f) {
                    f.addFilter(filter(known, name.equals("File")));
                }
            });
        } catch (Exception | LinkageError e) {
            LOG.warn("The log filter is off", e);
        }
    }

    /** Every appender asks its own filter; only one of them counts. */
    private static AbstractFilter filter(Pattern known, boolean counts) {
        AbstractFilter filter = new AbstractFilter() {
            @Override
            public Result filter(LogEvent event) {
                if (!matches(known, event.getLevel().name(), event.getLoggerName(),
                        event.getMessage().getFormattedMessage())) return Result.NEUTRAL;
                if (counts) HIDDEN.incrementAndGet();
                return Result.DENY;
            }
        };
        filter.start();
        return filter;
    }

    /** One pattern per line; empty lines and lines that start with # do not count. Null when there is none. */
    static Pattern compile(List<String> lines) {
        String all = lines.stream().filter(l -> !l.isBlank() && !l.startsWith("#"))
                .map(l -> "(?:" + l + ")").collect(Collectors.joining("|"));
        return all.isEmpty() ? null : Pattern.compile("^(?:" + all + ")", Pattern.DOTALL);
    }

    static boolean matches(Pattern known, String level, String logger, String message) {
        return known.matcher(level + " " + logger + ": " + message).find();
    }

    static void report() {
        LOG.info("{} known harmless log lines are only in debug.log (config/sithcompanion-quiet.txt)", HIDDEN.get());
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String target, String mixin) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> mine, Set<String> others) {
        Preload.start(); // all mixins are known now
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String name, ClassNode node, String mixin, IMixinInfo info) {}

    @Override
    public void postApply(String name, ClassNode node, String mixin, IMixinInfo info) {}
}
