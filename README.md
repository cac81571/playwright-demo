# Playwright Demo (Java + Maven + Edge)

Java Playwright プロジェクト。Maven でビルドし、Microsoft Edge でブラウザ自動化を行います。  
Cursor の **Playwright MCP** で自然言語指示から操作を試し、Java テストコードとして保存できます。

## 前提

- Java 17+
- Maven 3.9+
- Node.js 18+（Playwright MCP 用）

## セットアップ

```bash
# 依存関係の取得とコンパイル
mvn compile

# Edge ブラウザ（未インストールの場合）
mvn exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install msedge"
```

## 実行

```bash
# サンプル main
mvn exec:java

# 全テスト
mvn test

# 特定テスト
mvn test -Dtest=ExampleTodoMvcTest

# ブラウザを表示して実行（デバッグ用）
mvn test -Dplaywright.headed=true
mvn test -Dplaywright.headed=true -Dtest=TodoAddItemTest
```

## Playwright MCP（自然言語 → Java コード）

### 1. MCP サーバーを有効化

プロジェクトに `.cursor/mcp.json` を配置済みです（Edge ブラウザ設定）。

1. Cursor を再起動するか、**Settings → MCP** で `playwright` サーバーを有効化
2. 接続状態が緑になっていることを確認

### 2. 自然言語で操作

チャットで例のように指示します:

```
https://demo.playwright.dev/todomvc を開いて、
「買い物」と入力して Enter を押して。
操作を Java Playwright テストとして generated パッケージに保存して。
```

エージェントは Playwright MCP で Edge 上の操作を実行し、成功後に Java コードを  
`src/test/java/com/example/playwright/generated/` に保存します。

### 3. MCP 設定

| ファイル | 内容 |
|---|---|
| `.cursor/mcp.json` | Cursor 用 MCP サーバー定義 |
| `config/playwright-mcp.json` | Edge (`msedge`) と codegen 設定 |

MCP の codegen は TypeScript ですが、`.cursor/rules/playwright-java-codegen.mdc` により  
エージェントが Java に変換して保存します。

## プロジェクト構成

```
src/main/java/com/example/playwright/
  App.java              … サンプル main
  PlaywrightEdge.java   … Edge 起動ヘルパー
src/test/java/com/example/playwright/
  BaseEdgeTest.java     … JUnit 5 基底クラス
  generated/            … MCP から生成したテスト（ここに保存）
config/
  playwright-mcp.json   … Playwright MCP 設定
.cursor/
  mcp.json              … Cursor MCP 設定
  rules/                … Java コード生成ルール
```

## 参考

- [Playwright Java](https://playwright.dev/java/)
- [Playwright MCP](https://playwright.dev/docs/getting-started-mcp)
