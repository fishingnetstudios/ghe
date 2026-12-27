package example.warps.interaction.picker;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

final class PickersTest {
  @Test
  void combinesCategoryAndSearch() {
    String key = "minecraft:entity.enderman.teleport";
    assertTrue(Pickers.matches(key, "teleport", "entity"));
    assertFalse(Pickers.matches(key, "teleport", "block"));
    assertFalse(Pickers.matches(key, "click", "entity"));
    assertTrue(Pickers.matches("custom:unknown", "unknown", "other"));
    assertTrue(Pickers.matches(key, "", "all"));
  }
}
