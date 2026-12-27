package example.warps.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import example.warps.WarpsPlugin;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class WarpCommand {
  private final WarpsPlugin host;

  public WarpCommand(WarpsPlugin host) {
    this.host = host;
  }

  public LiteralCommandNode<CommandSourceStack> build() {
    return Commands.literal("warps")
        .executes(ctx -> list(ctx.getSource().getSender()))
        .then(
            Commands.literal("reload")
                .requires(src -> src.getSender().hasPermission("warps.reload"))
                .executes(ctx -> {
                  host.reload();
                  ctx.getSource().getSender().sendMessage(Component.text("Warp reload requested."));
                  return 1;
                }))
        .then(
            Commands.literal("reply")
                .then(
                    Commands.argument("token", StringArgumentType.word())
                        .then(
                            Commands.argument("text", StringArgumentType.greedyString())
                                .executes(ctx ->
                                    ctx.getSource().getSender() instanceof Player player
                                            && host.reply(
                                                player,
                                                StringArgumentType.getString(ctx, "token"),
                                                StringArgumentType.getString(ctx, "text"))
                                        ? 1
                                        : 0))))
        .then(
            Commands.argument("name", StringArgumentType.greedyString())
                .executes(ctx -> {
                  CommandSender sender = ctx.getSource().getSender();
                  if (sender instanceof Player player)
                    return host.travel(player, StringArgumentType.getString(ctx, "name"));
                  sender.sendMessage(Component.text("Only players can travel."));
                  return 0;
                }))
        .build();
  }

  private int list(CommandSender sender) {
    if (!host.available(sender)) return 0;
    if (sender instanceof Player player) host.open(player);
    else
      sender.sendMessage(
          Component.text(
              "Warps: "
                  + String.join(
                      ", ", host.snapshot().warps().keySet().stream().sorted().toList())));
    return 1;
  }
}
