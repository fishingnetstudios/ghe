package io.github.fishingnetstudios.ghe.interaction.dialog.internal;

import static com.google.common.base.Preconditions.checkArgument;

import io.github.fishingnetstudios.ghe.interaction.dialog.DialogInput;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Paper's numeric getters can coerce tags. Check the flat, server-serialized
 * compound before reading values through the public response view. Never parse
 * arbitrary nested NBT or decode the text ourselves.
 */
final class ResponseShape {
  private static final String QUOTED = "(?:\"(?:[^\"\\\\]++|\\\\.)*+\"|'(?:[^'\\\\]++|\\\\.)*+')";
  private static final Pattern FIELD =
      Pattern.compile(
          "\\s*(?:\"([\\p{L}\\p{Nd}_]+)\"|'([\\p{L}\\p{Nd}_]+)'|([\\p{L}\\p{Nd}_]+))\\s*:\\s*("
              + QUOTED
              + "|[01][bB]|[-+0-9.eE]+[fF])\\s*([,}])");

  private ResponseShape() {}

  static void validate(String tag, List<DialogInput> inputs) {
    if (inputs.isEmpty()) {
      checkArgument(tag.equals("{}"), "Unexpected dialog data");
      return;
    }
    checkArgument(tag.startsWith("{"), "Expected compound");
    Map<String, DialogInput> remaining = new HashMap<>();
    for (DialogInput input : inputs) remaining.put(input.key(), input);
    Matcher matcher = FIELD.matcher(tag);
    int offset = 1;
    for (int i = 0; i < inputs.size(); i++) {
      checkArgument(matcher.region(offset, tag.length()).lookingAt(), "Unexpected dialog field");
      String name =
          matcher.group(1) != null
              ? matcher.group(1)
              : matcher.group(2) != null ? matcher.group(2) : matcher.group(3);
      DialogInput field = remaining.remove(name);
      checkArgument(field != null, "Unexpected dialog field");
      String token = matcher.group(4);
      checkArgument(
          switch (field) {
            case DialogInput.Toggle ignored -> token.endsWith("b") || token.endsWith("B");
            case DialogInput.Range ignored -> token.endsWith("f") || token.endsWith("F");
            default -> token.startsWith("\"") || token.startsWith("'");
          },
          "Invalid tag type for %s",
          field.key());
      checkArgument(
          matcher.group(5).equals(remaining.isEmpty() ? "}" : ","), "Wrong number of fields");
      offset = matcher.end();
    }
    checkArgument(offset == tag.length(), "Unexpected trailing data");
  }
}
