package example.warps.config;

import io.github.fishingnetstudios.config.meta.Describe;
import io.github.fishingnetstudios.ghe.config.model.MenuConfig;
import io.github.fishingnetstudios.ghe.config.model.TextPromptConfig;

public final class Screens {
  @io.github.fishingnetstudios.config.meta.Optional
  @Describe("Both layouts reserve a warps:adventure region. Defaults to false.")
  private boolean adventureRegion;

  public boolean adventureRegion() {
    return adventureRegion;
  }

  @Describe("Paginated warp list, with management controls.")
  private MenuConfig manager;

  @Describe("Public warp list.")
  private MenuConfig browser;

  @Describe("Text input choices, one per medium.")
  private TextPromptConfig input;

  public MenuConfig list(boolean manage) {
    return manage ? manager : browser;
  }

  public TextPromptConfig input() {
    return input;
  }
}
