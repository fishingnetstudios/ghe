package example.warps.interaction;

import example.warps.config.Snapshot;
import example.warps.warp.Arrival;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition;

/** Actions that must outlive the originating inventory. */
public sealed interface Departure {
  record Direct(String name) implements Departure {}

  record Guide(DialogDefinition screen) implements Departure {}

  record Trip(String name, Snapshot reviewed, Arrival arrival) implements Departure {
    public boolean current(Snapshot active) {
      return active.screens() == reviewed.screens()
          && reviewed.warps().containsKey(name)
          && reviewed.data().entries().get(name).equals(active.data().entries().get(name));
    }
  }
}
