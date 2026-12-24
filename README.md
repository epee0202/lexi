# Lexi — ゼロから目指す TOEIC 700 英語学習アプリ

英語初心者（0レベル）から TOEIC 700 点を目指すための、完全オフライン動作の Android 学習アプリです。

## 主な技術構成
- **言語 / UI**: Kotlin + Jetpack Compose (Material 3)
- **パッケージ名**: `com.epee0202.lexi`
- **minSdk / targetSdk**: 26 / 35
- **ローカルDB**: Room（ログイン不要・完全オフライン保存）
- **音声再生**: Android 標準 `TextToSpeech`（`en-US` / `en-GB` 切り替え対応）
- **CI/CD**: GitHub Actions (`.github/workflows/release-apk.yml`) による APK 自動ビルド & GitHub Releases 公開

## MVP 機能
1. **ホーム画面**: 今日の解答数、連続学習日数、正答率、今日の目標進捗、各モードへの導線、設定ダイアログ（TTSアクセント切替・Part 5 制限時間切替・履歴リセット）
2. **基礎文法モード**: 中学英文法〜TOEIC頻出 5単元（品詞・SVO語順・時制・前置詞・接続詞）の解説カード（例文TTS再生つき）＋各単元3問の確認4択クイズ
3. **単語フラッシュカード**: 単語・発音記号(IPA)・TTS再生ボタン・品詞・日本語意味・例文。「覚えた」「まだ」の2択で Room に保存
4. **Part 5 ドリル**: 4択穴埋め問題、1問30秒カウントダウンタイマー（設定で20秒に変更可）、解答後に日本語の簡潔な文法解説・和訳・完成文TTS再生を表示
5. **弱点復習モード**: 間違えた問題（基礎文法 / Part 5）および「まだ」にした単語だけを再出題

## コンテンツJSONの差し替え・追加方法
学習コンテンツはすべて `app/src/main/assets/content/` 配下に JSON で格納しています。

- `grammar_units.json` — 基礎文法（単元ごとの解説カードと確認クイズ）
- `vocabulary_cards.json` — 単語フラッシュカード（初期30語）
- `part5_questions.json` — Part 5 短文穴埋め問題（初期20問）

各アイテムの `id` をユニークに保ったまま JSON を追加・編集するだけで、アプリへそのまま反映されます。JSON の整合性は `./gradlew testDebugUnitTest` 内の `ContentAssetsValidationTest` で自動検証されます。

## ローカルビルド手順
```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```
生成された APK は `app/build/outputs/apk/debug/app-debug.apk` に出力されます。

## GitHub Actions での APK 自動リリース
`.github/workflows/release-apk.yml` が設定されています。
- **タグプッシュ**: `v*` タグ（例: `git tag v0.1.0 && git push origin v0.1.0`）をプッシュすると、ユニットテスト実行・Debug APK ビルド後、GitHub Releases に自動アップロードされます。
- **手動実行**: GitHub の Actions タブから `Release Debug APK` ワークフローを `Run workflow` (`workflow_dispatch`) で実行することもできます。
