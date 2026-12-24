# Lexi — ゼロから目指す TOEIC 700 英語学習アプリ

英語初心者（0レベル）から TOEIC 700 点を目指すための、完全オフライン動作の Android 学習アプリです。

## 主な技術構成
- **言語 / UI**: Kotlin + Jetpack Compose (Material 3)
- **パッケージ名**: `com.epee0202.lexi`
- **minSdk / targetSdk**: 26 / 35
- **ローカルDB**: Room（ログイン不要・完全オフライン保存）
- **音声再生**: Android 標準 `TextToSpeech`（`en-US` / `en-GB` 切り替え対応）
- **CI/CD**: GitHub Actions (`.github/workflows/release-apk.yml`) による APK 自動ビルド & GitHub Releases 公開

## 収録コンテンツと学習モード（v0.2.0）
合計 **235問 + 解説カード45枚 + 単語200語** を完全オフラインで収録しています。

1. **ホーム画面**: 今日の解答数、連続学習日数、正答率、今日の目標進捗、全6モードへの導線、設定ダイアログ（TTSアクセント切替・Part 5 制限時間切替・履歴リセット）
2. **基礎文法（全15単元・解説カード45枚・確認クイズ60問）**: 品詞・SVO文型・時制・前置詞・接続詞・代名詞・主語と動詞の一致・受動態・助動詞・不定詞・動名詞・分詞・比較・関係詞・仮定法＆倒置を網羅
3. **単語フラッシュカード（全200語・10カテゴリ）**: 発音記号(IPA)・TTS再生ボタン・品詞・日本語意味・短例文・和訳。カテゴリ＆習得状態フィルタ対応、「覚えた」「まだ」を Room に保存
4. **Part 5 ドリル（全100問・10ジャンル）**: 4択穴埋め問題、ジャンル別絞り込み、1問30秒カウントダウンタイマー（設定で20秒に変更可）、日本語の簡潔な文法解説・和訳・完成文 TTS 再生
5. **Part 6 長文穴埋め（全10文書・40問）**: 社内メール・顧客メール・広告・通知・社内メモなど1文書×4空欄（文挿入問題を含む）、全文和訳切替・完成文 TTS 読み上げ対応
6. **Part 7 読解（全10文書・35問）**: チャット・広告・社内通達・求人票・請求書・スケジュール・ニュース記事・ダブルパッセージ（2文書照合）まで網羅、全文和訳切替・TTS 読み上げ対応
7. **弱点復習モード**: 基礎文法・Part 5・Part 6・Part 7 で間違えた問題（パッセージ付き）および「まだ」にした単語だけを再出題

## コンテンツJSONの差し替え・追加方法
学習コンテンツはすべて `app/src/main/assets/content/` 配下に JSON で格納しています。

- `grammar_units.json` — 基礎文法（15単元 / 60問）
- `vocabulary_cards.json` — 単語フラッシュカード（200語）
- `part5_questions.json` — Part 5 短文穴埋め（100問）
- `part6_passages.json` — Part 6 長文穴埋め（10文書 / 40問）
- `part7_passages.json` — Part 7 読解（10文書 / 35問）

各アイテムの `id` をユニークに保ったまま JSON を追加・編集するだけでアプリに反映されます。整合性は `./gradlew testDebugUnitTest` で自動検証されます。

## ローカルビルド手順
```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```
生成された APK は `app/build/outputs/apk/debug/app-debug.apk` に出力されます。

## GitHub Actions での APK 自動リリース
`.github/workflows/release-apk.yml` が設定されています。
- **固定署名による上書き更新対応**: リポジトリ Secrets（`ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`）に保存した固定キーストアで毎回署名するため、`v0.2.1` 以降は学習履歴を保持したまま上書きアップデートできます。
- **タグプッシュ**: `v*` タグ（例: `git tag v0.2.1 && git push origin v0.2.1`）をプッシュすると、ユニットテスト実行・Debug APK ビルド後、GitHub Releases に自動アップロードされます。
- **手動実行**: GitHub の Actions タブから `Release Debug APK` ワークフローを `Run workflow` (`workflow_dispatch`) で実行することもできます。
