package io.github.fishingnetstudios.ghe.interaction.dialog.internal;

import io.github.fishingnetstudios.ghe.version.MinecraftVersion;
import java.lang.reflect.InvocationTargetException;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/** Loads the bundled implementation relative to the host's relocated package. @since 0.1.1 */
@ApiStatus.Internal
public final class DialogLoader {
  private static final MinecraftVersion MINIMUM = new MinecraftVersion(1, 21, 7);

  private DialogLoader() {}

  public static @Nullable DialogBackend load(String version) {
    return load(version, DialogBackend.class.getClassLoader());
  }

  static @Nullable DialogBackend load(String version, ClassLoader loader) {
    if (!MinecraftVersion.parse(version).isAtLeast(MINIMUM)) return null;
    String name = DialogBackend.class.getPackageName() + ".PaperDialogs";
    try {
      return Class.forName(name, false, loader)
          .asSubclass(DialogBackend.class)
          .getConstructor()
          .newInstance();
    } catch (InvocationTargetException failure) {
      Throwable cause = failure.getCause();
      if (cause instanceof Error error) throw error;
      throw new IllegalStateException("Cannot initialize " + name, cause);
    } catch (ReflectiveOperationException failure) {
      throw new IllegalStateException("Cannot load " + name, failure);
    }
  }
}
