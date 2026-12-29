package io.github.fishingnetstudios.ghe.proxy;

import io.github.fishingnetstudios.ghe.interaction.internal.SharedViewers;
import org.bukkit.plugin.java.JavaPlugin;

/** Standalone provider. Dependent plugins own their services. @since 0.1.0 */
public final class GhePlugin extends JavaPlugin {
  private final ProxyMessaging.Replies replies = new ProxyMessaging.Replies();

  @Override
  public void onEnable() {
    replies.enable(this);
    SharedViewers.enable();
  }

  @Override
  public void onDisable() {
    SharedViewers.disable();
    replies.disable(this);
  }
}
