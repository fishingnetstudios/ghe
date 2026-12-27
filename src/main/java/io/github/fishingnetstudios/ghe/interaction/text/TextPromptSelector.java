package io.github.fishingnetstudios.ghe.interaction.text;

import io.github.fishingnetstudios.ghe.interaction.Medium;
import io.github.fishingnetstudios.ghe.interaction.Flow;
import io.github.fishingnetstudios.ghe.interaction.InteractionService;
import java.util.List;
import java.util.function.Function;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import static com.google.common.base.Preconditions.*;

/**
 * Ordered text alternatives. Copies a nonempty list and selects once at bind time.
 * Commands require a route and room for the full maximum reply, two spaces and
 * an eight-character token within the client's 256 UTF-16 units.
 * Cancellation, timeout and failed opens never select another alternative.
 * {@snippet :
 * TextPromptSelector names = new TextPromptSelector(List.of(
 *         new SignPrompt(List.of(), 0, 32, 200),
 *         new CommandPrompt(List.of(Component.text("Reply")), 32, 200)));
 * Flow<String, String> flow = names.bind(service, "/pets reply");
 * }
 * @since 0.1.0
 */
public record TextPromptSelector(List<TextPrompt> prompts) {
    public TextPromptSelector {
        prompts = List.copyOf(checkNotNull(prompts, "prompts"));
        checkArgument(!prompts.isEmpty(), "Expected at least one prompt");
    }

    /** Returns the alternatives in preference order, including duplicates. @since 0.1.0 */
    public List<Medium> mediums() {
        return prompts.stream().map(TextPrompt::medium).toList();
    }

    /**
     * Binds without a placed sign.
     * @param service host interaction service
     * @param route reply command or null to disable command input
     * @return a reusable flow
     * @throws IllegalArgumentException for a malformed route or no supported prompt
     * @since 0.1.0
     */
    public Flow<String, String> bind(InteractionService service, @Nullable String route) {
        return bind(service, route, null);
    }

    /**
     * Bind on the host owner. Without virtual signs, the provider reserves a nearby
     * editable sign whose front supplies the initial text. It runs only at open time.
     * @param service host interaction service
     * @param route reply command or null to disable command input
     * @param placedSign optional provider for servers without virtual signs
     * @return a reusable flow
     * @throws IllegalArgumentException for a malformed route or no supported prompt
     * @since 0.1.0
     */
    public Flow<String, String> bind(InteractionService service, @Nullable String route,
                                     @Nullable Function<Player, Sign> placedSign) {
        return checkNotNull(service, "service").bind(this, route, placedSign);
    }
}
