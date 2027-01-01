package io.github.fishingnetstudios.ghe.interaction.dialog.internal;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class DialogLoaderTest {
  @Test
  void baselineNeverRequestsProvider() {
    ClassLoader forbidden =
        new ClassLoader() {
          @Override
          protected Class<?> loadClass(String name, boolean resolve) {
            throw new AssertionError(name);
          }
        };
    assertNull(DialogLoader.load("1.21.4", forbidden));
    assertNull(DialogLoader.load("1.21.6", forbidden));
  }

  @Test
  void supportedVersionsRequireTheBundledProvider() {
    for (String version : java.util.List.of("1.21.7", "1.21.10", "26.3", "26.3.1"))
      assertThrows(
          IllegalStateException.class, () -> DialogLoader.load(version, new ClassLoader(null) {}));
  }
}
