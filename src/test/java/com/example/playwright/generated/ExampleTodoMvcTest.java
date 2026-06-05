package com.example.playwright.generated;

import com.example.playwright.BaseEdgeTest;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * MCP で探索した操作を Java に変換したサンプル。
 * 新しいテストはこのパッケージに保存してください。
 */
public class ExampleTodoMvcTest extends BaseEdgeTest {

  @Test
  void addTodoItem() {
    page.navigate("https://demo.playwright.dev/todomvc");
    page.getByPlaceholder("What needs to be done?").fill("Buy groceries");
    page.getByPlaceholder("What needs to be done?").press("Enter");
    assertTrue(page.getByText("Buy groceries").isVisible());
  }

  @Test
  void navigateToPlaywrightDocs() {
    page.navigate("https://playwright.dev/java/");
    assertTrue(page.getByRole(AriaRole.HEADING).first().isVisible());
  }
}
