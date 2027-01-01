package io.github.fishingnetstudios.ghe.interaction.dialog;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Validated values detached from a single opening. Option IDs retain their spelling. @since 0.1.1 */
public final class DialogResponse {
  private final String actionId;
  private final Map<String, Object> values;
  private final Map<String, DialogInput> inputs;

  DialogResponse(String id, List<DialogInput> fields, Map<String, ?> raw) {
    actionId = checkNotNull(id, "actionId");
    checkArgument(raw.size() == fields.size(), "Unexpected dialog response field count");
    Map<String, Object> ordered = new LinkedHashMap<>();
    Map<String, DialogInput> schema = new HashMap<>();
    for (DialogInput field : fields) {
      Object value = raw.get(field.key());
      checkArgument(field.accepts(value), "Invalid or missing response for %s", field.key());
      ordered.put(field.key(), value);
      schema.put(field.key(), field);
    }
    values = Collections.unmodifiableMap(ordered);
    inputs = Map.copyOf(schema);
  }

  public String actionId() {
    return actionId;
  }

  public Map<String, Object> values() {
    return values;
  }

  private Object read(String key, Class<?> type) {
    checkArgument(
        type.isInstance(inputs.get(checkNotNull(key, "key"))),
        "Expected %s input at %s",
        type.getSimpleName(),
        key);
    return values.get(key);
  }

  public String text(String key) {
    return (String) read(key, DialogInput.Text.class);
  }

  public String option(String key) {
    return (String) read(key, DialogInput.Choice.class);
  }

  public float number(String key) {
    return (Float) read(key, DialogInput.Range.class);
  }

  public boolean bool(String key) {
    return (Boolean) read(key, DialogInput.Toggle.class);
  }
}
