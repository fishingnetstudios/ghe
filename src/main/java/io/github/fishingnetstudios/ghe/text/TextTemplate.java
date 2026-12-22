package io.github.fishingnetstudios.ghe.text;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import static com.google.common.base.Preconditions.checkNotNull;

/**
 * Unrendered MiniMessage source. Use unparsed placeholders for untrusted text.
 * {@snippet :
 * Component greeting = new TextTemplate("<green>Hello, <player>!")
 *     .render(Placeholder.unparsed("player", playerName));
 * }
 *
 * @since 0.1.0
 */
public record TextTemplate(String source) {
    public TextTemplate {
        checkNotNull(source, "source");
    }

    /**
     * Renders using the supplied placeholders and returns an immutable component.
     *
     * @since 0.1.0
     */
    public Component render(TagResolver... placeholders) {
        checkNotNull(placeholders, "placeholders");
        for (TagResolver placeholder : placeholders) {
            checkNotNull(placeholder, "placeholder");
        }
        return MiniMessage.miniMessage().deserialize(source, placeholders);
    }

    /**
     * Renders using the supplied placeholders and strips styles.
     *
     * @since 0.1.0
     */
    public String plain(TagResolver... placeholders) {
        return PlainTextComponentSerializer.plainText().serialize(render(placeholders));
    }
}
