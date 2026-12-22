package example.warps;

import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.NamingPolicy;
import io.github.fishingnetstudios.ghe.config.adapter.GheAdapters;

/** Shares the Warps schema settings between the plugin and ConfigDoc CLI. */
final class WarpsConfig {
    private WarpsConfig() {
    }

    static ConfigFactory createFactory() {
        return GheAdapters.register(new ConfigFactory.Builder())
                .useNamingPolicy(NamingPolicy.KEBAB_CASE)
                .build();
    }
}
