# 第 13 週：Nand2Tetris 課程 README

## 一、作業說明

本週參考 Nand2Tetris 課程教材第 13 章的延伸內容。教材以「See Chapter 13. It's your call!」鼓勵學習者依照自己的興趣，選擇想深入研究或實作的方向，並分享有趣的成果。

本資料夾保留參考教材中的 `more fun to go.txt`，並整理本課程的學習內容、各階段成果與後續延伸方向，作為 Nand2Tetris 課程的總覽 README。

## 二、Nand2Tetris 課程簡介

Nand2Tetris（The Elements of Computing Systems）是一套由底層硬體逐步建構完整計算機系統的實作課程。學習者從 NAND 邏輯閘開始，逐步完成算術邏輯單元、記憶體、中央處理器、組譯器、虛擬機與高階語言編譯器。

課程的核心概念是透過分層設計，理解電腦各個部分如何互相連結，而不是只把電腦當成一個可以執行程式的黑盒子。

## 三、主要學習階段

| 階段 | 主題 | 學習內容 |
|---|---|---|
| 1 | Boolean Logic | 使用 NAND 建立基本邏輯閘與組合電路 |
| 2 | Boolean Arithmetic | 建立加法器與 ALU，理解算術及邏輯運算 |
| 3 | Memory | 建立暫存器、RAM 等循序邏輯元件 |
| 4 | Machine Language | 認識 Hack 指令與組合語言程式 |
| 5 | Computer Architecture | 組合 CPU、記憶體與電腦系統 |
| 6 | Assembler | 將 Hack 組合語言轉換成機器碼 |
| 7–8 | Virtual Machine | 將 VM 指令轉換成 Hack 組合語言 |
| 9 | High-Level Language | 認識 Jack 語言與物件導向程式設計 |
| 10 | Compiler I | 實作詞彙分析與語法分析 |
| 11 | Compiler II | 完成 Jack 至 VM 的程式碼產生 |

## 四、課程實作成果

本學期透過不同階段的練習，逐步完成計算機系統的重要組成部分：

- **硬體設計：** 從基本邏輯閘延伸到 ALU、記憶體與 CPU。
- **低階程式設計：** 撰寫 Hack 組合語言，理解指令執行方式。
- **組譯器：** 分析符號與指令，將組合語言轉換成二進位機器碼。
- **虛擬機轉換器：** 將堆疊式 VM 指令轉換成 Hack 組合語言。
- **Jack 編譯器：** 透過 Tokenizer、CompilationEngine、SymbolTable 與 VMWriter 等模組，將 Jack 程式轉換成 VM 指令。

相關作業可以從本 Repository 的各週資料夾查看，例如 [HW10 組譯器](../HW10/)、[HW11 虛擬機](../HW11/) 與 [HW12 Jack 編譯器](../HW12/)。

## 五、第 13 章延伸方向

教材第 13 章採取開放式的學習方式，鼓勵學習者依照興趣選擇延伸題目。完成基礎課程後，可以考慮下列方向：

1. **擴充 Jack 編譯器：** 加入更完整的錯誤檢查、錯誤訊息與測試案例。
2. **研究作業系統：** 深入了解記憶體管理、程序執行及輸入輸出服務。
3. **延伸虛擬機：** 改善 VM Translator 的模組設計，並增加更多測試程式。
4. **研究計算機架構：** 探索快取記憶體、管線化或其他處理器設計概念。
5. **整合完整工具鏈：** 將 Jack 原始碼、編譯器、VM Translator 與 Hack 模擬器串接，觀察程式從高階語言到機器指令的完整流程。

以上是可供選擇的延伸方向，並非教材規定必須全部完成的項目。

## 六、學習心得

透過 Nand2Tetris，我逐漸理解電腦系統並不是由單一元件構成，而是由許多層次互相合作完成。從邏輯閘、算術運算、記憶體，到 CPU、組合語言、虛擬機與編譯器，每個階段都建立在前一階段的成果之上。

實作時最重要的收穫，是學會將複雜問題拆解成小模組，分別設計、測試，再整合成完整系統。尤其在組譯器、VM Translator 與 Jack 編譯器的開發過程中，讓我更清楚程式語言背後的轉換流程，也提升了除錯與分析問題的能力。

## 七、參考資料

- [Nand2Tetris 官方網站](https://www.nand2tetris.org/)
- [Nand2Tetris 課程教材與專案](https://www.nand2tetris.org/course)
- [參考範例：jennn19/_co 第 13 週](https://github.com/jennn19/_co/tree/main/13)

---

**課程：** Nand2Tetris  
**學生：** 吳京  
**學號：** 111410513  
**作業：** 第 13 週－Nand2Tetris README
