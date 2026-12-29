# Axiora 1.0.0 API ガイド

[English](API.md) | 日本語

リリース用 ZIP を展開し、以下のリンクから各モジュールの Javadoc を開いてください。各 Maven モジュールには、Javadoc とソースコードの JAR も含まれています。

| モジュール | 基本的な使い方 |
| --- | --- |
| [Reactive](../api/axiora-reactive/index.html) | 変更可能な状態には `Signal`、算出値のキャッシュには `Computed` を使います。コレクションを更新するときはリストを丸ごと置き換えます。 |
| [Forms](../api/axiora-forms/index.html) | `axModel` で `FormControl` を入力要素に結び付けます。`FormGroup` で複数の項目をまとめ、サービスの状態を変更する前に入力の検証結果を確認します。 |
| [Core](../api/axiora-core/index.html) | `@Component` にセレクターとテンプレートを指定します。サービスはコンストラクターで注入し、親とのデータの受け渡しには `@Input` と `@Output`、後処理には `DestroyRef` を使います。 |
| [JavaFX](../api/axiora-javafx/index.html) | JavaFX アプリケーションスレッドで `AxioraView` を作成し、`view()` が返すノードをシーンに配置します。終了時にはビューを閉じます。バックグラウンド処理の結果を UI スレッドに渡すには `UiExecutor` を使います。 |
| [UI](../api/axiora-ui/index.html) | [再利用できる UI 部品](README.ja.md#再利用できる-ui-部品) — 入力、選択、日付、確認ダイアログ、タブ、ツリー、表、編集グリッドなど全34種類 |

## はじめてのコンポーネント

[カウンター](../samples/counter/src/main/java/sample/counter/Counter.java)はシグナルに値を保持し、クリックするたびに更新します。[テンプレート](../samples/counter/src/main/java/sample/counter/counter.html)には算出したテキストが自動で反映されるため、描画処理を明示的に呼び出す必要はありません。JavaFX の起動と終了時の後処理は[ランチャー](../samples/counter/src/main/java/sample/Launcher.java)を参照してください。

リリース用 ZIP の展開先に `repository` フォルダーを作り、その中にリポジトリ用 ZIP を展開します。対応する JDK と Gradle の依存ライブラリを用意し、リリース用 ZIP の展開先を作業ディレクトリにして次のコマンドを実行します。

```sh
./gradle/gradlew -p gradle/samples/counter -PaxioraRepository="$PWD/repository" run
```

Windows では `gradle/gradlew.bat` を使い、リポジトリの場所を絶対パスで指定してください。

ルーティング、言語切り替え、非同期のユーザー検索を試すには、`./gradle/gradlew :samples:demo:run` を実行し、一覧からユーザーを選んで詳細画面を開きます。テンプレート構文、コンポーネントのライフサイクル、プロバイダー、テスト用フィクスチャについては、[日本語版 README](README.ja.md) を参照してください。
