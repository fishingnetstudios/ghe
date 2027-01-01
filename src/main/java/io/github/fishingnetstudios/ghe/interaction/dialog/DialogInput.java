package io.github.fishingnetstudios.ghe.interaction.dialog;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;

/** A named, immutable control. Text lengths count UTF-16 units. @since 0.1.1 */
public sealed interface DialogInput {
  String key();

  Component label();

  boolean accepts(Object value);

  private static void validate(String key, Component label, int width) {
    checkNotNull(label, "label");
    checkArgument(
        !checkNotNull(key, "key").isEmpty()
            && key.chars().allMatch(c -> c == '_' || Character.isLetterOrDigit((char) c)),
        "Invalid dialog input key: %s",
        key);
    checkArgument(width >= 1 && width <= 1024, "Expected width 1..1024 for %s", key);
  }

  /** Optional multiline limits. @since 0.1.1 */
  record Multiline(@Nullable Integer maxLines, @Nullable Integer height) {
    public Multiline {
      checkArgument(maxLines == null || maxLines > 0, "Expected positive line limit");
      checkArgument(height == null || height >= 1 && height <= 512, "Expected height 1..512");
    }
  }

  /** Free text, including the empty string. @since 0.1.1 */
  record Text(
      String key,
      Component label,
      int width,
      boolean labelVisible,
      String initial,
      int maxLength,
      @Nullable Multiline multiline)
      implements DialogInput {
    public Text {
      validate(key, label, width);
      checkArgument(
          maxLength > 0 && valid(checkNotNull(initial, "initial"), maxLength, multiline),
          "Invalid text or limit for %s",
          key);
    }

    /** Checks text length and line limits without rendering a label. @since 0.1.1 */
    public static boolean valid(String value, int max, @Nullable Multiline lines) {
      checkNotNull(value, "value");
      return value.length() <= max
          && (lines == null
              ? !value.contains("\n") && !value.contains("\r")
              : lines.maxLines() == null
                  || value.chars().filter(c -> c == '\n').count() < lines.maxLines());
    }

    public boolean accepts(Object value) {
      return value instanceof String s && valid(s, maxLength, multiline);
    }
  }

  /** Boolean with command-template substitutions. @since 0.1.1 */
  record Toggle(String key, Component label, boolean initial, String onTrue, String onFalse)
      implements DialogInput {
    public Toggle {
      validate(key, label, 1);
      checkNotNull(onTrue, "onTrue");
      checkNotNull(onFalse, "onFalse");
    }

    public boolean accepts(Object value) {
      return value instanceof Boolean;
    }
  }

  /** Stable option ID and optional visible name. @since 0.1.1 */
  record Option(String id, @Nullable Component display, boolean initial) {
    public Option {
      checkNotNull(id, "option ID");
    }
  }

  /** Ordered options. The first is selected when no initial selection is marked. @since 0.1.1 */
  record Choice(String key, Component label, int width, boolean labelVisible, List<Option> options)
      implements DialogInput {
    public Choice {
      validate(key, label, width);
      options = List.copyOf(checkNotNull(options, "options"));
      checkArgument(
          !options.isEmpty()
              && options.stream().filter(Option::initial).count() <= 1
              && options.stream().map(Option::id).distinct().count() == options.size(),
          "Expected unique options and at most one initial selection for %s",
          key);
    }

    public boolean accepts(Object value) {
      return options.stream().anyMatch(o -> o.id().equals(value));
    }
  }

  /** Slider in either direction. Step offsets use the initial value or midpoint. @since 0.1.1 */
  record Range(
      String key,
      Component label,
      int width,
      String labelFormat,
      float start,
      float end,
      @Nullable Float initial,
      @Nullable Float step)
      implements DialogInput {
    public Range {
      validate(key, label, width);
      checkNotNull(labelFormat, "labelFormat");
      checkArgument(
          validBounds(start, end, initial == null)
              && (initial == null || inBounds(initial, start, end)),
          "Invalid range or initial for %s",
          key);
      checkArgument(
          step == null || Float.isFinite(step) && step > 0,
          "Expected positive finite step for %s",
          key);
    }

    /** Checks finite bounds and span, including the midpoint when used. @since 0.1.1 */
    public static boolean validBounds(float start, float end, boolean useMidpoint) {
      return Float.isFinite(start)
          && Float.isFinite(end)
          && Float.isFinite(end - start)
          && (!useMidpoint || Float.isFinite(start + end));
    }

    /** Checks a value against either ordering of the endpoints. @since 0.1.1 */
    public static boolean inBounds(float value, float start, float end) {
      return value >= Math.min(start, end) && value <= Math.max(start, end);
    }

    public boolean accepts(Object value) {
      if (!(value instanceof Float f) || !inBounds(f, start, end)) return false;
      if (step == null) return true;
      float base = initial == null ? (start + end) / 2 : initial;
      float nearest = base + Math.round((f - base) / step) * step;
      return Float.isFinite(nearest) && Math.abs(nearest - f) <= 2 * Math.ulp(f);
    }
  }
}
