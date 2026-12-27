package example.warps.config;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.ghe.text.TextTemplate;

public final class Messages {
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

  public TextTemplate arrived() {
    return arrived;
  }

  public TextTemplate cooldown() {
    return cooldown;
  }

  public TextTemplate unavailable() {
    return unavailable;
  }

  public TextTemplate failed() {
    return failed;
  }
}
