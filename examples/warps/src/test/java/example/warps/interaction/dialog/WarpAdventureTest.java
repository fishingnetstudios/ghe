package example.warps.interaction.dialog;

import static org.junit.jupiter.api.Assertions.*;

import example.warps.warp.Arrival;
import java.util.*;
import org.junit.jupiter.api.Test;

final class WarpAdventureTest {
  @Test
  void filtersUseOneSortedPoolForBothPaths() {
    Map<String, Map<String, Object>> warps =
        Map.of("Island", at("sea"), "Ice", at("sea"), "Fire", at("nether"));
    assertEquals(List.of(), WarpAdventure.matches(warps, "fire", "sea"));
    assertEquals(List.of("Fire"), WarpAdventure.matches(warps, " FIRE ", null));
    assertEquals(List.of("Ice", "Island"), WarpAdventure.matches(warps, "i", "sea"));
    assertEquals(List.of("Fire", "Ice", "Island"), WarpAdventure.matches(warps, "", null));
    assertEquals("Fire", WarpAdventure.suggest(List.of("Fire"), null));
    List<String> names = WarpAdventure.matches(warps, "", null);
    for (String previous : names) {
      String next = WarpAdventure.suggest(names, previous);
      assertTrue(names.contains(next));
      assertNotEquals(previous, next);
    }
  }

  private Map<String, Object> at(String world) {
    return Map.of("destination", Map.of("world", world));
  }

  @Test
  void intensityIsIndependentOfSound() {
    assertEquals(12, Arrival.DEFAULT.count());
    assertTrue(Arrival.DEFAULT.sound());
    assertEquals(0, new Arrival(true, Arrival.Style.PORTAL, 0).count());
    assertEquals(6, new Arrival(false, Arrival.Style.SPARKS, 50).count());
    assertThrows(
        IllegalArgumentException.class, () -> new Arrival(false, Arrival.Style.DEFAULT, Float.NaN));
  }
}
