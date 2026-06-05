package com.example.playwright.generated;

import com.example.playwright.BaseEdgeTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Sauce Demo: ログイン → 先頭商品をカートに追加 → カート画面（Playwright MCP で記録）。
 * 各画面で初期表示・入力（操作）後のスクリーンショットと body テキストを保存する。
 */
public class SauceDemoLoginAddToCartTest extends BaseEdgeTest {

  private static final String BASE = "screenshots/saucedemo";

  @Test
  void loginAndAddFirstProductToCart() throws Exception {
    // 1. ログイン画面
    page.navigate("https://www.saucedemo.com/");
    saveScreenInitial(BASE, 1, "login");

    page.locator("#user-name").fill("standard_user");
    page.locator("#password").fill("secret_sauce");
    saveScreenAfterInput(BASE, 2, "login");

    page.locator("#login-button").click();

    // 2. 商品一覧画面
    assertTrue(page.url().contains("inventory"));
    assertTrue(page.getByText("Products").isVisible());
    saveScreenInitial(BASE, 3, "inventory");

    page.locator("[data-test='add-to-cart-sauce-labs-backpack']").click();
    assertTrue(page.locator("[data-test='shopping-cart-badge']").isVisible());
    saveScreenAfterInput(BASE, 4, "inventory");

    // 3. カート画面
    page.locator("[data-test='shopping-cart-link']").click();
    assertTrue(page.url().contains("cart"));
    saveScreenInitial(BASE, 5, "cart");

    assertTrue(page.getByText("Sauce Labs Backpack").isVisible());
    saveScreenAfterInput(BASE, 6, "cart");
  }
}
