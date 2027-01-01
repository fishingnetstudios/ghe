package io.github.fishingnetstudios.ghe.interaction.dialog.internal;

import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.fishingnetstudios.ghe.interaction.dialog.DialogInput;
import java.util.List;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.Test;

class ResponseShapeTest {
  @Test
  void checksWireTypesBeforePaperCanCoerceNumbers() {
    List<DialogInput> fields =
        List.of(
            new DialogInput.Text("a", Component.empty(), 200, true, "", 32, null),
            new DialogInput.Toggle("b", Component.empty(), true, "on", "off"),
            new DialogInput.Range("c", Component.empty(), 200, "format", 0, 10, null, null));
    ResponseShape.validate("{b:0b,a:\"hi,\\\"there\",c:2.0f}", fields);
    ResponseShape.validate("{'a':'', b:1b, c:0.0f}", fields);
    for (String bad :
        List.of(
            "{a:'',b:0b,c:1}",
            "{a:'',b:2b,c:1f}",
            "{a:'',b:1b,c:1f,d:'extra'}",
            "{a:'',b:1b,b:0b}",
            "{a:{},b:1b,c:1f}",
            "{}")) {
      assertThrows(IllegalArgumentException.class, () -> ResponseShape.validate(bad, fields), bad);
    }
  }
}
