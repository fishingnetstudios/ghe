package example.warps;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.ghe.text.TextTemplate;

final class Messages {
    @Describe({
            "MiniMessage sent after a successful teleport. <warp> inserts the selected warp name.",
            "For example, '<green>Arrived at <warp>.</green>'"
    })
    private TextTemplate arrived;
    @Describe({
            "MiniMessage sent when a cooldown is active. <seconds> inserts the remaining whole seconds.",
            "For example, '<yellow>Wait <seconds>s before using this warp again.</yellow>'"
    })
    private TextTemplate cooldown;
    @Describe({
            "MiniMessage sent when the destination world is unavailable.",
            "For example, '<red>The destination is unavailable.</red>'"
    })
    private TextTemplate unavailable;
    @Describe({
            "MiniMessage sent when the teleport fails after the destination has been resolved.",
            "For example, '<red>Travel failed.</red>'"
    })
    private TextTemplate failed;

    TextTemplate arrived() {
        return arrived;
    }

    TextTemplate cooldown() {
        return cooldown;
    }

    TextTemplate unavailable() {
        return unavailable;
    }

    TextTemplate failed() {
        return failed;
    }
}
