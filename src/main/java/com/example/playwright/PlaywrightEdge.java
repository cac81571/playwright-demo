package com.example.playwright;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;

public final class PlaywrightEdge {

  private PlaywrightEdge() {
  }

  public static Browser launch(Playwright playwright) {
    return launch(playwright, false);
  }

  /** @param headed false のとき headless（CI 向け）、true のとき Edge ウィンドウを表示 */
  public static Browser launch(Playwright playwright, boolean headed) {
    return playwright.chromium().launch(
        new BrowserType.LaunchOptions()
            .setChannel("msedge")
            .setHeadless(!headed));
  }

  public static Browser launchHeaded(Playwright playwright) {
    return launch(playwright, true);
  }
}
