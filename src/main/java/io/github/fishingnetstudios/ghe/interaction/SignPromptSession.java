package io.github.fishingnetstudios.ghe.interaction;

import static com.google.common.base.Preconditions.*;

import io.github.fishingnetstudios.ghe.interaction.text.SignPrompt;
import io.papermc.paper.math.BlockPosition;
import io.papermc.paper.math.Position;
import java.util.List;
import java.util.function.Function;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.block.TileState;
import org.bukkit.block.sign.Side;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

final class SignPromptSession extends TextPromptSession {
  private final SignPrompt prompt;
  private final @Nullable Function<Player, Sign> placedSign;
  private Location location;

  SignPromptSession(
      SignPrompt prompt, String initial, @Nullable Function<Player, Sign> placedSign) {
    super(prompt, initial);
    this.prompt = prompt;
    this.placedSign = placedSign;
  }

  @Override
  void show() {
    sendInstructions(prompt.messages());
    if (!active()) return;
    Player player = player();
    Location origin = player.getLocation();
    if (service().prompts.signs == null) {
      checkState(placedSign != null, "Missing sign provider");
      Sign sign = checkNotNull(placedSign.apply(player), "No reserved sign");
      if (!active()) return;
      checkArgument(
          sign.isPlaced()
              && sign.getWorld().equals(origin.getWorld())
              && origin.distanceSquared(sign.getLocation()) <= 16
              && !sign.isWaxed(),
          "Expected a nearby editable sign");
      location = sign.getLocation();
      player.openSign(sign, Side.FRONT);
      return;
    }
    int offset = Math.floorMod(service().nextPosition++, 9);
    int y =
        Math.clamp(
            origin.getBlockY() + 2,
            origin.getWorld().getMinHeight(),
            origin.getWorld().getMaxHeight() - 1);
    location =
        new Location(
            origin.getWorld(),
            origin.getBlockX() + offset % 3 - 1,
            y,
            origin.getBlockZ() + offset / 3 - 1);
    Sign sign = (Sign) Material.OAK_SIGN.createBlockData().createBlockState();
    for (int i = 0; i < 4; i++) {
      sign.getSide(Side.FRONT)
          .line(i, i == 0 && !initial.isEmpty() ? Component.text(initial) : prompt.signLine(i));
    }
    player.sendBlockChange(location, sign.getBlockData());
    player.sendBlockUpdate(location, sign);
    service().prompts.signs.show(player, Position.block(location));
  }

  boolean matches(BlockPosition position) {
    return location != null
        && player().getWorld().equals(location.getWorld())
        && location.getBlockX() == position.blockX()
        && location.getBlockY() == position.blockY()
        && location.getBlockZ() == position.blockZ();
  }

  void sign(List<Component> submitted) {
    answer(prompt.capture(submitted));
  }

  @Override
  protected void close() {
    Player player = player();
    if (location != null
        && player.getWorld().equals(location.getWorld())
        && location.isChunkLoaded()) {
      Block block = location.getBlock();
      player.sendBlockChange(location, block.getBlockData());
      if (block.getState() instanceof TileState state) player.sendBlockUpdate(location, state);
    }
    location = null;
  }
}
