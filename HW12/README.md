# Nand2Tetris Jack Compiler — Project 11

以 Java 實作的 Jack-to-VM 編譯器，依照 Nand2Tetris Project 11 的語言結構，將 `.jack` 原始碼轉換成 `.vm` 指令。

## 執行需求

- Java JDK 11 或更新版本

## 編譯程式

```bash
javac JackCompiler.java
```

## 編譯單一 Jack 檔案

```bash
java JackCompiler path/to/Main.jack
```

## 編譯整個資料夾

```bash
java JackCompiler path/to/Project11Folder
```

程式會編譯指定資料夾第一層的所有 `.jack` 檔案，並在同一個資料夾產生同名的 `.vm` 檔案。若測試資料分成多個子資料夾，請分別執行，例如：

```bash
java JackCompiler tests/Seven
java JackCompiler tests/Average
java JackCompiler tests/Square
java JackCompiler tests/Pong
```

## 程式架構

- **Tokenizer**：移除註解，辨識關鍵字、符號、識別字、整數與字串常數。
- **CompilationEngine**：使用遞迴下降方式解析 class、subroutine、statement、expression 等語法。
- **SymbolTable**：管理 static、field、argument、local 變數及其索引。
- **VMWriter**：輸出 VM push、pop、算術、流程控制、function、call、return 指令。

## 支援語法

類別與變數宣告、constructor/function/method、參數與區域變數、let、if/else、while、do、return、整數與字串常數、關鍵字常數、陣列存取、子程序呼叫、單元與二元運算。

## 測試範例

`tests` 資料夾放置參考指定 Project 11 範例整理的 Jack 測試程式，包含 Seven、Average、Square、Pong 等範例。編譯器會在各測試資料夾中產生對應的 VM 檔案。

## 注意事項

本程式負責 Jack 原始碼到 VM 指令的轉換。若要執行產生的 VM 程式，還需要 Nand2Tetris VM Emulator 及相對應的 Jack OS VM 程式庫。本專案未包含模擬器與作業系統。
