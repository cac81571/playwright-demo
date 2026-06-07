package com.example.playwright;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

public abstract class BaseEdgeTest {

  protected static Playwright playwright;
  protected static Browser browser;

  protected BrowserContext context;
  protected Page page;

  /** {@code -Dplaywright.headed=true} で Edge ウィンドウを表示（省略時は headless） */
  private static boolean isHeaded() {
    return Boolean.parseBoolean(System.getProperty("playwright.headed", "false"));
  }

  @BeforeAll
  static void launchBrowser() {
    playwright = Playwright.create();
    browser = PlaywrightEdge.launch(playwright, isHeaded());
  }

  @AfterAll
  static void closeBrowser() {
    if (browser != null) {
      browser.close();
      browser = null;
    }
    if (playwright != null) {
      playwright.close();
      playwright = null;
    }
  }

  @BeforeEach
  void createContextAndPage() {
    context = browser.newContext();
    page = context.newPage();
  }

  @AfterEach
  void closeContext() {
    context.close();
  }

  /** 画面の初期表示（{@code {seq}-{screen}-initial.png} / {@code .txt}）。{@code seq} はテスト内で一意・昇順。 */
  protected void saveScreenInitial(String directory, int sequence, String screen) throws Exception {
    saveScreenshotWithBodyText(Path.of(directory, String.format("%02d-%s-initial.png", sequence, screen)));
  }

  /** 画面での入力・操作後（{@code {seq}-{screen}-after-input.png} / {@code .txt}）。{@code seq} は直前より大きい一意の番号。 */
  protected void saveScreenAfterInput(String directory, int sequence, String screen) throws Exception {
    saveScreenshotWithBodyText(Path.of(directory, String.format("%02d-%s-after-input.png", sequence, screen)));
  }

  /**
   * PNG スクリーンショットと、同じベース名の {@code .txt}（{@code body} クローンの {@code innerText}）を保存する。
   * クローン上でフォーム要素を現在値のテキストに差し替え、通常の {@code innerText} に値が含まれるようにする。
   *
   * <p>置換記号: {@code (値)} 入力・編集可能テキスト, {@code [ラベル]} ボタン類,
   * {@code ■/□} チェックボックス, {@code ●/○} ラジオ, {@code [選択肢▽]} プルダウン,
   * {@code (—)} 空欄, パスワードは {@code (*…)} でマスク。
   */
  protected void saveScreenshotWithBodyText(Path screenshotPath) throws Exception {
    Files.createDirectories(screenshotPath.getParent());
    page.screenshot(new Page.ScreenshotOptions().setPath(screenshotPath));

    String baseName = screenshotPath.getFileName().toString().replaceFirst("\\.[^.]+$", "");
    Path textPath = screenshotPath.resolveSibling(baseName + ".txt");
    Files.writeString(textPath, collectBodyInnerTextWithFormValues(), StandardCharsets.UTF_8);
  }

  /** {@code body} をクローンし、フォーム要素を現在値のテキストに差し替えたうえで {@code innerText} を返す。 */
  private String collectBodyInnerTextWithFormValues() {
    return (String) page.evaluate(BODY_INNER_TEXT_SCRIPT);
  }

  private static final String BODY_INNER_TEXT_SCRIPT =
      """
      () => {
        const body = document.body;
        const holder = document.createElement('div');
        holder.setAttribute('aria-hidden', 'true');
        holder.style.cssText =
            'position:fixed;left:-99999px;top:0;width:' + body.clientWidth + 'px;';
        const replica = document.createElement('div');
        replica.innerHTML = body.innerHTML;
        holder.appendChild(replica);
        document.documentElement.appendChild(holder);

        try {
          const EMPTY = '(—)';
          const isVisible = (el) => {
            const style = window.getComputedStyle(el);
            return style.display !== 'none'
                && style.visibility !== 'hidden'
                && el.type !== 'hidden';
          };
          const replaceWithText = (target, text) => {
            target.replaceWith(document.createTextNode(text));
          };
          const asValue = (text) => (text ? '(' + text + ')' : EMPTY);
          const asAction = (text) => '[' + (text || '—') + ']';
          const fieldHint = (el) =>
              (el.placeholder || el.getAttribute('aria-label') || '').trim();
          const textInputValue = (value, el) => {
            const trimmed = (value ?? '').trim();
            if (trimmed) return asValue(trimmed);
            const hint = fieldHint(el);
            return hint ? asValue('— ' + hint) : EMPTY;
          };
          const maskPassword = (value, el) => {
            const trimmed = (value ?? '').trim();
            if (!trimmed) {
              const hint = fieldHint(el);
              return hint ? asValue('— ' + hint) : EMPTY;
            }
            return asValue('*'.repeat(Math.min(trimmed.length, 12)));
          };

          const origFields = body.querySelectorAll('input, textarea, select, button');
          const replicaFields = replica.querySelectorAll('input, textarea, select, button');
          origFields.forEach((orig, index) => {
            const replicaEl = replicaFields[index];
            if (!replicaEl || !isVisible(orig)) return;

            if (orig.tagName === 'TEXTAREA') {
              replaceWithText(replicaEl, textInputValue(orig.value, orig));
              return;
            }
            if (orig.tagName === 'SELECT') {
              const selected = Array.from(orig.selectedOptions)
                  .map((option) => option.text.trim())
                  .filter(Boolean)
                  .join(', ');
              replaceWithText(replicaEl, selected ? '[' + selected + '▽]' : '[—▽]');
              return;
            }
            if (orig.tagName === 'BUTTON') {
              const label = orig.innerText.trim() || orig.value || fieldHint(orig);
              replaceWithText(replicaEl, asAction(label));
              return;
            }

            const type = (orig.getAttribute('type') || 'text').toLowerCase();
            if (['hidden', 'image', 'file'].includes(type)) return;
            if (type === 'password') {
              replaceWithText(replicaEl, maskPassword(orig.value, orig));
            } else if (type === 'checkbox') {
              replaceWithText(replicaEl, orig.checked ? '■' : '□');
            } else if (type === 'radio') {
              replaceWithText(replicaEl, orig.checked ? '●' : '○');
            } else if (['submit', 'button', 'reset'].includes(type)) {
              replaceWithText(replicaEl, asAction(orig.value || fieldHint(orig)));
            } else if (type === 'range') {
              const max = orig.max || '100';
              replaceWithText(replicaEl, asValue(orig.value + '/' + max));
            } else {
              replaceWithText(replicaEl, textInputValue(orig.value, orig));
            }
          });

          const origEditables = body.querySelectorAll(
              '[contenteditable]:not([contenteditable="false"])');
          const replicaEditables = replica.querySelectorAll(
              '[contenteditable]:not([contenteditable="false"])');
          origEditables.forEach((orig, index) => {
            const replicaEl = replicaEditables[index];
            if (!replicaEl || !isVisible(orig)) return;
            replaceWithText(replicaEl, textInputValue(orig.innerText, orig));
          });

          return replica.innerText;
        } finally {
          holder.remove();
        }
      }
      """;
}
