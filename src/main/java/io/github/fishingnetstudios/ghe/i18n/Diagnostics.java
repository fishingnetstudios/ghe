package io.github.fishingnetstudios.ghe.i18n;

import io.github.fishingnetstudios.ghe.config.ConfigException;
import io.github.fishingnetstudios.ghe.text.TextTemplate;
import java.util.Locale;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import static com.google.common.base.Preconditions.checkNotNull;

/**
 * Formats structured configuration failures using Ghe's bundled translations.
 * {@snippet :
 * logger.warning(Diagnostics.format(failure, operatorLocale));
 * }
 *
 * @since 0.1.0
 */
public final class Diagnostics {
    private Diagnostics() {
    }

    /**
     * Formats the failure for the requested locale, with English for unsupported locales.
     * Inserts diagnostic arguments as literal text. Uses the original failure message when
     * the key is unknown or rendering fails.
     *
     * @since 0.1.0
     */
    public static String format(ConfigException failure, Locale locale) {
        checkNotNull(failure, "failure");
        checkNotNull(locale, "locale");
        try {
            String source = DiagnosticMessages.select(locale).message(failure.key());
            if (source != null) {
                TagResolver[] arguments = failure.arguments().entrySet().stream()
                        .map(entry -> Placeholder.unparsed(entry.getKey(), entry.getValue()))
                        .toArray(TagResolver[]::new);
                String location = failure.file() + (failure.propertyPath().isEmpty()
                        ? "" : " → " + failure.propertyPath());
                return location + ": " + new TextTemplate(source).plain(arguments);
            }
        } catch (RuntimeException ignored) {
            return failure.getMessage();
        }
        return failure.getMessage();
    }
}
