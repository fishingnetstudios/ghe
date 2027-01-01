package io.github.fishingnetstudios.ghe.interaction.text;

import io.github.fishingnetstudios.ghe.interaction.Medium;
import net.kyori.adventure.text.event.ClickEvent;

/**
 * A reusable definition for one input medium. Each invocation gets a fresh session.
 * Blank answers cancel. Answers over maxLength UTF-16 units interrupt the flow.
 * @since 0.1.0
 */
public sealed interface TextPrompt
    permits SignPrompt, CommandPrompt, ChatPrompt, BookPrompt, DialogPrompt {
  /** Marks a command suggestion in an instruction component. @since 0.1.0 */
  ClickEvent REPLY = ClickEvent.suggestCommand("/ghe:reply");

  /** The single input surface. @since 0.1.0 */
  Medium medium();

  /** Maximum number of UTF-16 units. @since 0.1.0 */
  int maxLength();

  /** Timeout for each opening, in ticks. Dialog prompts return zero when disabled. @since 0.1.0 */
  long timeoutTicks();
}
