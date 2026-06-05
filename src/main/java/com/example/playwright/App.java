package com.example.playwright;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

public class App {

  public static void main(String[] args) {
    try (Playwright playwright = Playwright.create()) {
      Browser browser = PlaywrightEdge.launch(playwright);
      Page page = browser.newPage();
      page.navigate("https://playwright.dev");
      System.out.println(page.title());
      browser.close();
    }
  }
}
