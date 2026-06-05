package com.example.playwright.generated;

import com.example.playwright.BaseEdgeTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TodoMVC で「買い物」を追加する操作（Playwright MCP で記録）。
 * 各画面で初期表示・入力後のスクリーンショットと body テキストを保存する。
 */
public class TodoAddItemTest extends BaseEdgeTest {

  private static final String BASE = "screenshots/todomvc";

  @Test
  void addShoppingTodo() throws Exception {
    page.navigate("https://demo.playwright.dev/todomvc");
    saveScreenInitial(BASE, 1, "todo");

    page.getByPlaceholder("What needs to be done?").fill("買い物");
    page.getByPlaceholder("What needs to be done?").press("Enter");
    assertTrue(page.getByText("買い物").isVisible());
    saveScreenAfterInput(BASE, 2, "todo");
  }
}
