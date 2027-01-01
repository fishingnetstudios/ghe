package io.github.fishingnetstudios.ghe.config.model.dialog;

import io.github.fishingnetstudios.config.context.Context;
import io.github.fishingnetstudios.config.context.PropertyScope;
import io.github.fishingnetstudios.ghe.config.ValidationContext;
import java.util.Map;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

@ApiStatus.Internal
public final class DialogSupport {
  private DialogSupport() {}

  // Config's default normalizer omits false and zero even for nullable or default-true fields.
  public static @Nullable Object preserve(Context context, @Nullable Object value) {
    if ((Boolean.FALSE.equals(value)
            || value instanceof Number n && Math.abs(n.floatValue()) < 1e-8)
        && context.getScope(0) instanceof PropertyScope scope
        && scope.getContainer() != null) scope.getContainer().put(scope.getSetting(), value);
    return value;
  }

  public static void require(
      ValidationContext context, String field, boolean valid, String reason) {
    if (!valid) throw context.error(field, "ghe.dialog.invalid", Map.of("reason", reason), reason);
  }
}
