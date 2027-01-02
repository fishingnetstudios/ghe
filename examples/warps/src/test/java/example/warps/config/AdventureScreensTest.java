package example.warps.config;

import static org.junit.jupiter.api.Assertions.*;

import example.warps.interaction.Departure;
import example.warps.storage.WarpData;
import example.warps.warp.Arrival;
import io.github.fishingnetstudios.ghe.concurrent.Prepared;
import io.github.fishingnetstudios.ghe.config.model.dialog.DialogConfig;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class AdventureScreensTest {
  @TempDir Path folder;

  @Test
  void bundledPagesMatchFlowAndRejectBrokenEdits() throws Exception {
    Prepared.Builder candidate = new Prepared.Builder();
    AdventureScreens.load(
        candidate, WarpsConfig.loader(), folder, Set.of(Locale.ENGLISH, Locale.FRENCH));
    for (AdventureScreens.Page page : AdventureScreens.Page.values()) {
      Path file = folder.resolve(page.file());
      DialogConfig config =
          candidate.include(WarpsConfig.loader().prepare(file, DialogConfig.class));
      page.validate(config.render());
    }
    reject(AdventureScreens.Page.BOARDING_PASS, "id: depart", "id: back");
    reject(AdventureScreens.Page.FILTERS, "key: local", "key: nearby");
    reject(AdventureScreens.Page.PREFERENCES, "end: 100", "end: 200");
    reject(AdventureScreens.Page.GUIDE, "minecraft:server_links", "test:guide");
  }

  @Test
  void departureRequiresTheSamePublishedScreensAndReviewedEntry() throws Exception {
    Path file = Path.of(getClass().getResource("/warps.yml").toURI());
    WarpData data = WarpData.read(new Prepared.Builder(), WarpsConfig.loader(), file);
    Snapshot snapshot = new Snapshot(data, null, null, null, new Screens(), null);
    Departure.Trip trip = new Departure.Trip("spawn", snapshot, Arrival.DEFAULT);
    assertTrue(trip.current(snapshot));
    assertFalse(trip.current(new Snapshot(data, null, null, null, new Screens(), null)));
    assertFalse(trip.current(snapshot.withData(new WarpData(data.settings(), Map.of(), ""))));
    assertFalse(
        trip.current(
            snapshot.withData(
                new WarpData(
                    data.settings(), Map.of("spawn", Map.of("cooldown-seconds", 20)), ""))));
    assertNull(Arrival.DEFAULT.particle(snapshot.warps().get("spawn")));
  }

  private void reject(AdventureScreens.Page page, String from, String to) throws Exception {
    Path file = folder.resolve(page.file());
    Files.writeString(file, Files.readString(file).replace(from, to));
    DialogConfig config =
        new Prepared.Builder().include(WarpsConfig.loader().prepare(file, DialogConfig.class));
    assertThrows(IllegalArgumentException.class, () -> page.validate(config.render()));
  }
}
