package io.github.fishingnetstudios.ghe.version;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class MinecraftVersionTest {
  @Test
  void minimumIncludesTheReleaseItself() {
    MinecraftVersion minimum = new MinecraftVersion(1, 21, 7);
    assertFalse(MinecraftVersion.parse("1.21.6").isAtLeast(minimum));
    assertTrue(MinecraftVersion.parse("1.21.7").isAtLeast(minimum));
    assertTrue(MinecraftVersion.parse("26.3").isAtLeast(minimum));
  }

  @Test
  void omittedPatchIsZero() {
    assertEquals(MinecraftVersion.parse("26.3.0"), MinecraftVersion.parse("26.3"));
    assertEquals(0, MinecraftVersion.parse("26.3").compareTo(new MinecraftVersion(26, 3, 0)));
  }

  @Test
  void ordersReleasesNumerically() {
    List<String> releases =
        List.of("1.21.6", "1.21.7", "1.21.10", "1.22", "26.3", "26.3.1", "26.10");
    for (int index = 1; index < releases.size(); index++) {
      MinecraftVersion earlier = MinecraftVersion.parse(releases.get(index - 1));
      MinecraftVersion later = MinecraftVersion.parse(releases.get(index));
      assertTrue(earlier.compareTo(later) < 0);
      assertTrue(later.compareTo(earlier) > 0);
    }
  }

  @Test
  void rejectsMalformedReleasesAndBuildNumbers() {
    for (String input :
        List.of(
            "unknown", "26", "26.3.", "1.21.-1", "26.3.0.277", "26.3-build.277", "1.21.2147483648"))
      assertThrows(IllegalArgumentException.class, () -> MinecraftVersion.parse(input), input);
    assertThrows(IllegalArgumentException.class, () -> new MinecraftVersion(1, -1, 0));
  }
}
