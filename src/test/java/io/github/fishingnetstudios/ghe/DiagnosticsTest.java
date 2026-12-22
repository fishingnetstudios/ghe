package io.github.fishingnetstudios.ghe;

import io.github.fishingnetstudios.ghe.config.ConfigException;
import io.github.fishingnetstudios.ghe.i18n.Diagnostics;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class DiagnosticsTest {
    @Test
    void formatsDiagnosticsForLocalesRepresentedInTheChart() {
        ConfigException failure = failure("yaml_location", Map.of("line", "37", "column", "49"));
        String english = Diagnostics.format(failure, Locale.ENGLISH);
        for (String tag : List.of("en-US", "en-GB", "en-CA", "en-AU", "en-IN", "en-SG")) {
            assertEquals(english, Diagnostics.format(failure, Locale.forLanguageTag(tag)), tag);
        }
        for (String tag : List.of("de-DE", "fr-FR", "fr-CA", "zh-CN", "zh-TW", "zh-SG", "nl-NL", "fi-FI",
                "pl-PL", "ru-RU", "ja-JP", "pt-BR", "hi-IN", "ko-KR", "cs-CZ", "tr-TR", "vi-VN",
                "it-IT", "es-ES", "sv-SE", "sv-FI", "id-ID", "ms-SG", "ta-SG", "ta-IN")) {
            String message = Diagnostics.format(failure, Locale.forLanguageTag(tag));
            assertTrue(message.startsWith("settings.yml → settings: "), tag);
            assertTrue(message.contains("37") && message.contains("49"), tag);
            assertNotEquals(english, message, tag);
        }
    }

    @Test
    void choosesChineseScriptFromTheRegionUnlessExplicitlySpecified() {
        ConfigException failure = failure("read", Map.of());
        assertEquals("settings.yml → settings: 无法读取 YAML。",
                Diagnostics.format(failure, Locale.forLanguageTag("zh-CN")));
        assertEquals("settings.yml → settings: 無法讀取 YAML。",
                Diagnostics.format(failure, Locale.forLanguageTag("zh-TW")));
        assertEquals(Diagnostics.format(failure, Locale.forLanguageTag("zh-TW")),
                Diagnostics.format(failure, Locale.forLanguageTag("zh-Hant-CN")));
    }

    @Test
    void fallsBackAndKeepsArgumentsLiteral() {
        ConfigException failure = failure("item.enchantment", Map.of("key", "<red>example"));
        assertEquals("settings.yml → settings: Unknown enchantment <red>example.",
                Diagnostics.format(failure, Locale.forLanguageTag("ar")));
        assertTrue(Diagnostics.format(failure, Locale.forLanguageTag("vi")).contains("<red>example"));

        ConfigException unknown = failure("untranslated", Map.of());
        assertEquals(unknown.getMessage(), Diagnostics.format(unknown, Locale.FRANCE));
    }

    private static ConfigException failure(String key, Map<String, String> arguments) {
        return new ConfigException("ghe.config." + key, arguments, Path.of("settings.yml"), "settings",
                "English exception fallback.", null);
    }
}
