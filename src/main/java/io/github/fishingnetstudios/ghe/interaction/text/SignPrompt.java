package io.github.fishingnetstudios.ghe.interaction.text;

import static com.google.common.base.Preconditions.*;

import io.github.fishingnetstudios.ghe.interaction.Medium;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

/** Use up to four lines. Captured lines through the inclusive index must be empty. @since 0.1.0 */
public record SignPrompt(
    List<Component> lines,
    int captureInputUntilIndex,
    List<Component> messages,
    int maxLength,
    long timeoutTicks)
    implements TextPrompt {
  /** Creates a sign with no additional chat instructions. @since 0.1.0 */
  public SignPrompt(
      List<Component> lines, int captureInputUntilIndex, int maxLength, long timeoutTicks) {
    this(lines, captureInputUntilIndex, List.of(), maxLength, timeoutTicks);
  }

  public SignPrompt {
    messages = CommandPrompt.instructions(List.copyOf(checkNotNull(messages, "messages")), null);
    lines = List.copyOf(checkNotNull(lines, "lines"));
    checkArgument(lines.size() <= 4, "Expected at most four sign lines");
    checkArgument(
        captureInputUntilIndex >= 0 && captureInputUntilIndex < Math.max(1, lines.size()),
        "Expected captureInputUntilIndex between 0 and %s",
        Math.max(0, lines.size() - 1));
    for (int i = 0; i < lines.size() && i <= captureInputUntilIndex; i++) {
      checkArgument(
          Component.empty().equals(lines.get(i)),
          "Expected empty captured sign line at index %s",
          i);
    }
    checkArgument(maxLength > 0 && timeoutTicks > 0, "Expected positive length and timeout");
  }

  @Override
  public Medium medium() {
    return Medium.SIGN;
  }

  /** Returns a configured line or an empty component. @since 0.1.0 */
  public Component signLine(int index) {
    checkArgument(index >= 0 && index < 4, "Expected sign index 0 to 3");
    return index < lines.size() ? lines.get(index) : Component.empty();
  }

  /** Joins captured lines as plain text with newlines. @since 0.1.0 */
  public String capture(List<Component> submitted) {
    return submitted.stream()
        .limit((long) captureInputUntilIndex + 1)
        .map(PlainTextComponentSerializer.plainText()::serialize)
        .collect(java.util.stream.Collectors.joining("\n"));
  }
}
