package io.github.fishingnetstudios.ghe.interaction.dialog.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.papermc.paper.event.player.PlayerCustomClickEvent;
import org.junit.jupiter.api.Test;

class PaperDialogsTest {
  @Test
  void loadsProviderWithOnlyPaperApiAndNoServerInternals() {
    DialogBackend backend = DialogLoader.load("1.21.7");
    assertInstanceOf(PaperDialogs.class, backend);
    assertTrue(backend.managed());
    assertEquals(PlayerCustomClickEvent.class, backend.event());
    assertNull(Dismissal.resolve());
  }
}
