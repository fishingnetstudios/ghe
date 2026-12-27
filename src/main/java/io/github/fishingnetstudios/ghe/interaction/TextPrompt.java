package io.github.fishingnetstudios.ghe.interaction;

import io.papermc.paper.math.BlockPosition;
import io.papermc.paper.math.Position;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.block.TileState;
import org.bukkit.block.sign.Side;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerEditBookEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Nullable;

import static com.google.common.base.Preconditions.*;

/**
 * Ordered text input options. Bind on the host owner before publishing. COMMAND uses
 * a host-registered route accepting a token and text. CHAT is best effort and may be
 * relayed by other plugins. BOOK requires the viewer to use a writable book.
 * Supply at most four sign lines. Use Component.empty() for every configured line
 * from zero through captureInputUntilIndex, inclusive. An empty list implies one input line.
 * {@snippet :
 * Flow<String, String> names = settings.bind(service, "/pets reply");
 * service.open(player, names, "Buddy", result -> handle(result));
 * }
 * @since 0.1.0
 */
public record TextPrompt(List<Medium> mediums, Component bookTitle, List<Component> messages,
                         List<Component> lines,
                         int captureInputUntilIndex, int maxLength, long timeoutTicks) {
    public enum Medium { SIGN, COMMAND, CHAT, BOOK }

    /** Mark a component with this click event to bind the viewer's reply suggestion at open time.
     * @since 0.1.0
     */
    public static final ClickEvent REPLY = ClickEvent.suggestCommand("/ghe:reply");

    public TextPrompt {
        mediums = List.copyOf(mediums);
        checkArgument(!mediums.isEmpty(), "Expected at least one medium");
        checkNotNull(bookTitle, "bookTitle");
        messages = List.copyOf(messages);
        lines = List.copyOf(lines);
        checkArgument(lines.size() <= 4, "Expected at most four sign lines");
        checkArgument(captureInputUntilIndex >= 0 && captureInputUntilIndex < Math.max(1, lines.size()),
                "Expected captureInputUntilIndex between 0 and %s", Math.max(0, lines.size() - 1));
        for (int i = 0; i < lines.size() && i <= captureInputUntilIndex; i++) {
            checkArgument(Component.empty().equals(lines.get(i)), "Expected empty captured sign line at index %s", i);
        }
        checkArgument(maxLength > 0 && timeoutTicks > 0, "Expected positive length and timeout");
    }

    private static boolean marked(Component component) {
        return REPLY.equals(component.clickEvent()) || component.children().stream().anyMatch(TextPrompt::marked);
    }

    private static Component resolve(Component component, @Nullable ClickEvent suggestion) {
        Component result = REPLY.equals(component.clickEvent()) ? component.clickEvent(suggestion) : component;
        if (result.children().isEmpty()) return result;
        return result.children(result.children().stream().map(child -> resolve(child, suggestion)).toList());
    }

    List<Component> instructions(@Nullable ClickEvent suggestion) {
        if (messages.stream().anyMatch(TextPrompt::marked)) {
            return messages.stream().map(message -> resolve(message, suggestion)).toList();
        }
        if (suggestion == null) return messages;
        return messages.stream().map(message -> message.clickEvent() == null
                ? message.clickEvent(suggestion) : message).toList();
    }

    Component signLine(int index) {
        return index < lines.size() ? lines.get(index) : Component.empty();
    }

    String capture(List<Component> submitted) {
        return submitted.stream().limit((long) captureInputUntilIndex + 1)
                .map(PlainTextComponentSerializer.plainText()::serialize)
                .collect(java.util.stream.Collectors.joining("\n"));
    }

    public Flow<String, String> bind(InteractionService service, @Nullable String route) {
        return bind(service, route, null);
    }

    /**
     * The optional baseline provider reserves an existing nearby sign for this viewer.
     * Its current front text supplies the initial prompt on servers without virtual signs.
     * @since 0.1.0
     */
    public Flow<String, String> bind(InteractionService service, @Nullable String route,
                                     @Nullable Function<Player, Sign> placedSign) {
        checkNotNull(service);
        if (route != null) checkArgument(route.startsWith("/") && !route.substring(1).isBlank(), "Missing reply command");
        Medium selected = mediums.stream().filter(medium -> switch (medium) {
            case SIGN -> service.prompts.signs != null || placedSign != null;
            case COMMAND -> route != null;
            default -> true;
        }).findFirst().orElseThrow(() -> new IllegalArgumentException("No supported input medium in " + mediums));
        return (player, initial) -> new Active(selected, route, checkNotNull(initial), placedSign);
    }

    final class Active extends Session<String> {
        private final Medium medium;
        private final String route;
        private final String initial;
        private final @Nullable Function<Player, Sign> placedSign;
        private String token;
        private Location location;
        private int bookSlot = -1;
        private NamespacedKey tag;

        Active(Medium medium, String route, String initial, @Nullable Function<Player, Sign> placedSign) {
            this.placedSign = placedSign;
            this.medium = medium;
            this.route = route;
            this.initial = initial;
            checkArgument(initial.length() <= maxLength, "Initial text too long");
        }

        @Override
        protected void open() {
            token = UUID.randomUUID().toString();
            scheduleTimeout(timeoutTicks);
            Player player = player();
            switch (medium) {
                case CHAT -> {
                    service().capture(this);
                    sendInstructions(null);
                }
                case COMMAND -> sendInstructions(ClickEvent.suggestCommand(route + " " + token + " " + initial));
                case SIGN -> showSign(player);
                case BOOK -> issueBook(player);
            }
        }

        private void sendInstructions(@Nullable ClickEvent suggestion) {
            for (Component message : instructions(suggestion)) {
                if (!active()) return;
                player().sendMessage(message);
            }
        }

        private void showSign(Player player) {
            Location origin = player.getLocation();
            if (service().prompts.signs == null) {
                Sign sign = checkNotNull(placedSign.apply(player), "No reserved sign");
                if (!active()) return;
                checkArgument(sign.isPlaced() && sign.getWorld().equals(origin.getWorld())
                        && origin.distanceSquared(sign.getLocation()) <= 16 && !sign.isWaxed(),
                        "Expected a nearby editable sign");
                location = sign.getLocation();
                player.openSign(sign, Side.FRONT);
                return;
            }
            int offset = Math.floorMod(service().nextPosition++, 9);
            int y = Math.clamp(origin.getBlockY() + 2, origin.getWorld().getMinHeight(), origin.getWorld().getMaxHeight() - 1);
            location = new Location(origin.getWorld(), origin.getBlockX() + offset % 3 - 1, y,
                    origin.getBlockZ() + offset / 3 - 1);
            Sign sign = (Sign) Material.OAK_SIGN.createBlockData().createBlockState();
            for (int i = 0; i < 4; i++) {
                sign.getSide(Side.FRONT).line(i, i == 0 && !initial.isEmpty() ? Component.text(initial) : signLine(i));
            }
            player.sendBlockChange(location, sign.getBlockData());
            player.sendBlockUpdate(location, sign);
            service().prompts.signs.show(player, Position.block(location));
        }

        private void issueBook(Player player) {
            bookSlot = player.getInventory().firstEmpty();
            if (bookSlot < 0 || bookSlot > 8) {
                bookSlot = -1;
                submit(Transition.interrupt(InterruptionReason.NO_FREE_HOTBAR_SLOT));
                return;
            }
            tag = new NamespacedKey(plugin(), "prompt");
            ItemStack book = new ItemStack(Material.WRITABLE_BOOK);
            book.editMeta(BookMeta.class, meta -> {
                meta.getPersistentDataContainer().set(tag, PersistentDataType.STRING, token);
                if (!initial.isEmpty()) meta.addPages(Component.text(initial));
                meta.displayName(bookTitle);
            });
            player.getInventory().setItem(bookSlot, book);
            sendInstructions(null);
        }

        boolean issued(@Nullable ItemStack item) {
            return medium == Medium.BOOK && tag != null && item != null && item.getType() == Material.WRITABLE_BOOK
                    && token.equals(item.getPersistentDataContainer().get(tag, PersistentDataType.STRING));
        }

        void book(PlayerEditBookEvent event) {
            if (medium != Medium.BOOK || !token.equals(event.getPreviousBookMeta()
                    .getPersistentDataContainer().get(tag, PersistentDataType.STRING))) return;
            Player player = player();
            int slot = issued(player.getInventory().getItemInMainHand()) ? player.getInventory().getHeldItemSlot() : 40;
            if (!issued(player.getInventory().getItem(slot))) return;
            String value = event.getNewBookMeta().pages().stream()
                    .map(PlainTextComponentSerializer.plainText()::serialize)
                    .collect(java.util.stream.Collectors.joining("\n"));
            event.setCancelled(true);
            dispatch(openCount(), () -> {
                if (issued(player.getInventory().getItem(slot))) answer(value);
                else submit(Transition.interrupt(InterruptionReason.BOOK_REPLACED));
            });
        }

        boolean matches(BlockPosition position) {
            return location != null && player().getWorld().equals(location.getWorld())
                    && location.getBlockX() == position.blockX() && location.getBlockY() == position.blockY()
                    && location.getBlockZ() == position.blockZ();
        }

        void sign(List<Component> submitted) {
            answer(capture(submitted));
        }

        boolean reply(String key, String value) {
            if (medium != Medium.COMMAND || !token.equals(key)) return false;
            answer(value);
            return true;
        }

        void cancelInput() { submit(Transition.cancel()); }

        void answer(String value) {
            if (value == null || value.isBlank()) cancelInput();
            else if (value.length() > maxLength) submit(Transition.interrupt(InterruptionReason.INPUT_TOO_LONG));
            else submit(Transition.complete(value));
        }

        @Override
        protected void suspend(boolean retain) { close(); }

        @Override
        protected void close() {
            Player player = player();
            if (location != null && player.getWorld().equals(location.getWorld()) && location.isChunkLoaded()) {
                Block block = location.getBlock();
                player.sendBlockChange(location, block.getBlockData());
                if (block.getState() instanceof TileState state) player.sendBlockUpdate(location, state);
            }
            location = null;
            if (bookSlot >= 0) {
                if (issued(player.getItemOnCursor())) player.setItemOnCursor(null);
                for (int i = 0; i < player.getInventory().getSize(); i++) {
                    if (issued(player.getInventory().getItem(i))) player.getInventory().setItem(i, null);
                }
                bookSlot = -1;
            }
        }
    }
}
