package example.warps.storage;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.*;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class WarpDataTest {
  @TempDir Path directory;

  @Test
  void preservesTemplatesAndOrdersIndependentChanges() throws Exception {
    String yaml =
        """
        warps:
          spawn:
            icon: {name: '<green><warp>', material: 'minecraft:compass'}
          market: {cooldown-seconds: 0}
        """;
    WarpData base = new WarpData(null, WarpData.parse(yaml), yaml);
    String first = base.encode(new Change("market", "market", Map.of("cooldown-seconds", 1)));
    WarpData next = new WarpData(null, WarpData.parse(first), first);
    String last = next.encode(new Change("market", "market", Map.of("cooldown-seconds", 0)));
    assertEquals(base.entries(), WarpData.parse(last));
    assertThrows(
        IllegalArgumentException.class, () -> base.encode(new Change(null, "spawn", Map.of())));
    assertThrows(
        IllegalArgumentException.class, () -> base.encode(new Change("market", "spawn", Map.of())));
    String renamed = base.encode(new Change("market", "on", Map.of("cooldown-seconds", 0)));
    assertTrue(WarpData.parse(renamed).containsKey("on"));
    Path file = Files.writeString(directory.resolve("warps.yml"), yaml);
    next.commit(file, yaml);
    assertThrows(IllegalStateException.class, () -> base.commit(file, yaml));
    assertEquals(first, Files.readString(file));
  }

  @Test
  void validatesNamesAndDeletion() {
    for (String value : java.util.List.of(" ", "reply abc", "reload", "a\nb", "==", "x".repeat(33)))
      assertFalse(Change.valid(value));
    Map<String, Object> entries = new LinkedHashMap<>();
    entries.put("one", Map.of());
    Change removal = new Change("one", "one", null);
    removal.apply(entries);
    assertTrue(entries.isEmpty());
    assertThrows(IllegalArgumentException.class, () -> removal.apply(entries));
  }
}
