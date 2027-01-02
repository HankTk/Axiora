# Axiora 1.0.0

[English](README.md) | 日本語

Axiora は Angular の設計を参考にした Java デスクトップ UI フレームワークです。Java でコンポーネントを作成し、HTML と CSS で記述した画面を JavaFX WebView に表示します。

![Axiora のデモ画面。左側にナビゲーション、右側にカウンターとユーザー一覧を表示](images/axiora-playground.png)

## テンプレートディレクティブ

条件付き表示には `*axIf`、リストには `*axFor`、フォームの双方向バインディングには `*axModel` を使います。`[(axModel)]` も同じ意味です。コンポーネントでは `[(count)]` のようにプロパティ名をそのまま使います。

```html
<input *axModel="name">
<ul *axIf="!users().isEmpty()">
    <li *axFor="let user of users(); track user.id">{{ user.name }}</li>
</ul>
```

## クイックスタート

`gradle/`、`libraries/`、`samples/` があるプロジェクトルートでターミナルを開きます。`docs/` にいる場合は先に `cd ..` を実行してください。JDK 21 と GUI 環境を用意し、以下から起動コマンドを選びます。ウィンドウを閉じるとターミナルに戻ります。

### macOS と Linux

**Demo** ではカウンター、ユーザー管理、画面遷移、言語切り替えを試せます。

```sh
./gradle/gradlew :samples:demo:run
```

**Counter** は単一のコンポーネントを表示します。**Increment** を押すと値が増えます。[Java コントローラー、HTML、CSS](../samples/counter/src/main/java/sample/counter/) は同じフォルダーにあります。

```sh
./gradle/gradlew :samples:counter:run
```

### Windows PowerShell

```powershell
# Demo
.\gradle\gradlew.bat :samples:demo:run

# Counter
.\gradle\gradlew.bat :samples:counter:run
```

どちらもプロジェクト内のライブラリを直接使い、Gradle が依存先を自動でビルドします。ローカル Maven リポジトリへの公開は不要です。独立した Counter の配布方法は[配布](#配布)を参照してください。

## 1. 動作要件

- コンパイル対象は Java 21 で、実行にも JDK 21 を推奨します。Apple Silicon 搭載 Mac では ARM64 版を使います。JDK 25 でも動作確認済みです。
- 付属の Gradle Wrapper は Gradle 9.8.0 と JavaFX 21.0.8 を使います。初回は Gradle、プラグイン、依存ライブラリの取得にインターネット接続が必要です。
- GUI 環境を用意してください。各 OS の検証状況、Java 25 の警告、同梱ライセンスは[リリース情報](RELEASE.md)を参照してください。

### macOS でのプロジェクト用 JDK

この環境では JDK 21 を `.jdks/jdk21/` に配置しています。プロジェクトルートから見た Java ホームは `$PWD/.jdks/jdk21/Contents/Home` です。Finder で **⌘ + Shift + .（ピリオド）** を押すと `.jdks/` などの隠しフォルダーを表示できます。

[Gradle wrapper](../gradle/gradlew) は `JAVA_HOME` が未設定、21 未満の JDK を指定、または移動前の `build/jdk21/Contents/Home` を指定している場合に、プロジェクト用 JDK を自動選択します。JDK 21 以上を明示した場合はその設定を優先します。`.jdks/` は Git の管理対象外です。新しくクローンした環境では別途 JDK を用意してください。

### Homebrew でのセットアップ（macOS）

JDK が必要な場合は以下の手順でインストールし、現在のシェルで使えるようにします。

```sh
brew install openjdk@21
export JAVA_HOME="$(brew --prefix openjdk@21)/libexec/openjdk.jdk/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"
```

### 起動環境の確認

`java -version` でシェル、`./gradle/gradlew --version` で Gradle が使う JDK を確認できます。Wrapper がプロジェクト用 JDK を選ぶと両者が異なる場合があります。シェルでも同じ JDK を使うには、プロジェクトルートで以下を実行します。

```sh
export JAVA_HOME="$PWD/.jdks/jdk21/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"
```

| 症状 | 確認事項 |
| --- | --- |
| Wrapper が見つからない | `gradle/gradlew` があるプロジェクトルートで実行します。 |
| macOS または Linux で実行権限がない | `chmod +x gradle/gradlew` で実行権限を復元します。 |
| サンプルのタスクが見つからない | `./gradle/gradlew projects` で `:samples:demo` と `:samples:counter` を確認します。システムの Gradle では `gradle -p gradle projects` を使います。 |
| ウィンドウが開かない | GUI 環境で実行します。ヘッドレス環境については[テスト](#7-テスト)を参照してください。 |

## 2. Gradle のリンク先がルートまたは `gradle/` なら **Reload All Gradle Projects** で再同期します。新しくリンクする場合は `gradle/build.gradle` を選択し、付属の Wrapper を使用します。両方を同時にリンクする必要はありません。

1. `libraries/` と `samples/` の両方が見えるようにプロジェクトルートを開きます。
2. Gradle ツールウィンドウで `gradle/build.gradle` をリンクし、付属の Wrapper を使用します。ルートをリンク済みの場合は、先にそのリンクを解除します。`gradle/` がすでにリンクされている場合は **Reload All Gradle Projects** で再同期します。
3. Project SDK と Gradle JVM に JDK 21 を指定し、同期します。
4. Gradle ツールウィンドウで **samples** → **demo** または **counter** → **Tasks → application → run** を実行します。

IDE のターミナルでも[クイックスタート](#クイックスタート)のコマンドを使えます。JavaFX のモジュールパスと起動オプションは Gradle タスクが設定します。

## 3. プロジェクト構成

[Gradle の設定](../gradle/settings.gradle)で各ソースディレクトリと Gradle プロジェクトを対応付けます。例えば `./gradle/gradlew :axiora-core:test` は `libraries/core/` をテストします。

```text
Axiora/
├── .jdks/                 ローカル JDK（Git 管理外、clean 後も保持）
│   └── jdk21/Contents/Home/
├── build/                 clean で削除される成果物
│   ├── apps/              buildApp が生成する macOS アプリ
│   │   ├── Axiora Counter.app
│   │   └── Axiora Demo.app
│   ├── libraries/
│   └── samples/
├── docs/                  README、API ガイド、リリース情報、開発計画
├── settings.gradle
├── gradle/
│   ├── settings.gradle
│   ├── build.gradle
│   ├── gradlew
│   ├── gradlew.bat
│   ├── generate-component.gradle
│   ├── javafx-distribution.gradle
│   └── gradle/wrapper/
├── libraries/
│   ├── core/
│   ├── forms/
│   ├── javafx/
│   ├── reactive/
│   └── ui/
├── licenses/              サードパーティーのライセンス
├── samples/
│   ├── counter/
│   └── demo/
├── scripts/               配布物の検証
└── LICENSE
```

| Gradle プロジェクト | 役割 | 直接依存する Axiora モジュール |
| --- | --- | --- |
| `axiora-reactive` | シグナル、算出値、購読 | なし |
| `axiora-forms` | フォームの状態管理と入力検証 | reactive |
| `axiora-core` | コンポーネント、依存性注入、ライフサイクル、テンプレート、W3C DOM バインディング、ルーティング、国際化、非同期処理 | reactive, forms |
| `axiora-javafx` | WebView の描画、UI スレッドへの処理委譲、テスト用フィクスチャ | core |
| `axiora-ui` | 入力、選択、日付、確認ダイアログ、タブ、ツリー、チャート、表、編集グリッドなど全35種類 | core |
| `samples:demo` | デスクトップアプリ、翻訳、Bootstrap と Bootstrap Icons | javafx, ui |
| `samples:counter` | 単独でビルドできるカウンターの例 | javafx |

最初の 3 ライブラリは JavaFX なしで動作します。テンプレート、ルーティング、翻訳は core のコンポーネントスコープを共有します。Bootstrap はアプリ側に含めるため、利用者はスタイルを選べます。現在のレンダラーは JavaFX です。各 Gradle ライブラリは既存の Java パッケージ名を維持し、一部のパッケージが複数の JAR にまたがるため、Axiora はクラスパスに置きます。デスクトップ用ランチャーは OpenJFX をモジュールパスに置きます。

### ビルド成果物

`./gradle/gradlew build` でコンパイル、テスト、パッケージ作成を行います。各モジュールの成果物はルートの `build/` に集約されます。

| 成果物 | 出力先 |
| --- | --- |
| ライブラリの JAR | `build/libraries/<module>/libs/` |
| macOS アプリ（`buildApp`） | `build/apps/` |
| サンプルアプリ | `build/samples/counter/` と `build/samples/demo/` |
| テスト結果 | 各モジュールの出力先にある `reports/tests/test/index.html` |
| ソースから単独ビルドした Counter | `build/standalone/counter/` |
| ローカル Maven リポジトリ | `build/repository/1.0.0/` |
| リリース用アーカイブ | `build/distributions/` |

展開した Counter の ZIP は独自の `build/` を使います。展開済みリポジトリの使い方は [API ガイド](API.ja.md)を参照してください。

### 配布

#### macOS アプリ

`jpackage` を含む JDK 21 を使います。プロジェクトルートで次のコマンドを実行すると、`build/` 内の成果物をすべて削除し、両アプリを再生成します。[プロジェクト用 JDK](#macos-でのプロジェクト用-jdk) は `.jdks/` に残ります。

```sh
./gradle/gradlew clean buildApp
```

既存の成果物を残す場合は `clean` を省略します。

| 対象 | コマンド |
| --- | --- |
| 両方 | `./gradle/gradlew buildApp` |
| Demo のみ | `./gradle/gradlew :samples:demo:buildApp` |
| Counter のみ | `./gradle/gradlew :samples:counter:buildApp` |

Finder で `build/apps/` を開き、**Axiora Demo.app** または **Axiora Counter.app** をダブルクリックします。ビルドした Mac のアーキテクチャに対応する Java と JavaFX が同梱されるため、利用者は Java や Gradle をインストールせずに起動できます。Developer ID 署名と Apple の公証は行っていません。

#### リリース用アーカイブ

`./gradle/gradlew releaseZip` で対象環境向けの配布物一式を `build/distributions` に作成します。展開後は [API ガイド](API.ja.md)とサンプルをオフラインで参照できます。

プロジェクトルートで Wrapper を使って実行します。

```sh
./gradle/gradlew repositoryZip counterZip :samples:demo:distZip
./gradle/gradlew -p samples/counter run
```

最初のコマンドはソースとメタデータを含む 5 ライブラリをローカルの `build/repository/1.0.0` に配置します。外部への送信はありません。[Counter の単独ビルド](../samples/counter/build.gradle)は、この Maven リポジトリから `io.axiora:axiora-javafx:1.0.0` とその推移的依存関係を解決します。アプリ側で対象環境の OpenJFX 21.0.8 の controls と web を用意します。GUI テストには `testImplementation testFixtures('io.axiora:axiora-javafx:1.0.0')` を追加します。

- `build/distributions/axiora-1.0.0-repository.zip` をリポジトリ用ディレクトリに展開します。
- `build/distributions/axiora-1.0.0-counter.zip` を別のディレクトリに展開し、そこで `./gradlew -PaxioraRepository=/absolute/path/to/repository run` を実行します。Wrapper と起動設定は同梱されています。
- `build/samples/demo/distributions/demo-1.0.0.zip` を展開し、`demo-1.0.0/bin/demo` または `demo-1.0.0/bin/demo.bat` を実行します。対象環境の JavaFX とローカルリソースを含むので、配布先と同じ OS・アーキテクチャでビルドしてください。この ZIP には別途 JDK 21 または 25 が必要です。起動時に Gradle やネット接続は不要です。

macOS、Linux、または Git Bash を使える Windows の GUI 環境で、`JAVA_HOME` に対応する JDK を設定します。Gradle、プラグイン、依存関係をキャッシュした後、`./scripts/verify-distribution.sh` を実行します。Gradle をオフラインで使い、展開した 2 つのアーカイブからビルドし、両方のランチャーを `--smoke-test` で検証します。

### コンポーネントの生成

Java のクラス名とファイル名は PascalCase とし、末尾に `Component` を付けません。対応する HTML と CSS のファイル名は小文字のハイフン区切りにします。プロジェクトルートで次の Gradle タスクを実行します。

```bash
./gradle/gradlew :samples:demo:generateComponent -Pcomponent=features/orders/order-detail
```

`samples/demo/src/main/java/example/axiora/app/features/orders/orderdetail` に `OrderDetail.java`、`order-detail.html`、`order-detail.css` が生成されます。セレクターは `app-order-detail` です。パッケージ名は小文字、末尾の名前は小文字のハイフン区切りにします。不正な Java パッケージ名、親ディレクトリへの移動、既存ファイルの上書きは拒否されます。生成後は親の imports またはルート定義に登録します。

### 機能の追加

1. `example.axiora.app.features` の下に `orders` などのパッケージを作り、コントローラー、テンプレート、スタイルシートをまとめます。複数画面があれば `orders.list` や `orders.detail` に分け、共有モデルは `orders` に置きます。
2. `templateUrl` と `styleUrl` にはコントローラーからの相対ファイル名を指定します。Demo の `processResources` が Java ソース内の HTML と CSS を対応するパッケージにコピーするため、機能ごとのビルド設定は不要です。
3. 親の `imports` に登録し、親テンプレートにセレクターを追加します。ヘッダーなどの常設部品は `app.layout` に置きます。
4. アプリ共通のリソースは `samples/demo/src/main/resources` に置きます。`/styles.css` の先頭のスラッシュはクラスパスのルートを示します。テストは `samples/demo/src/test/java` の下に Java と同じパッケージ構成で追加します。

## 4. コンポーネント

### 再利用できる UI 部品

[Bootstrap 5.3 の対応一覧と追加予定](BOOTSTRAP.md) に各部品の使用例があります。アラート、バッジ、閉じるボタン、進捗バー、スピナーは Bootstrap の JavaScript なしで動作します。配色にはアプリ側の Bootstrap CSS を使用します。

カード（`ax-card`）、リスト（`ax-list-group`）、ボタン群（`ax-button-group`）は開始タグと終了タグの間に、親の変数やイベントを使った内容を配置できます。デモのユーザー一覧とヘッダーが使用例です。ユーザー詳細では、読み込み中だけ `ax-placeholder` を表示します。

ナビバー（`ax-navbar`）は幅 640 CSS ピクセル以下で折りたたみ表示になります。ユーザー一覧（`ax-pagination`）は 1 ページ 5 件です。初期状態から 3 人追加すると 2 ページ目に移ります。ユーザー詳細のパンくず（`ax-breadcrumb`）から一覧やデモに戻れます。

**UI 部品 → 組み合わせ例 → タスク設定** で、ドロップダウン（`ax-dropdown`）から優先度を選び、折りたたみ欄（`ax-collapse`）で下書きを編集できます。各優先度の説明はアコーディオン（`ax-accordion`）に表示します。優先度と下書きは「タスク」と共有します。矢印キー、Esc キー、フォーカス制御を有効にするには、[各部品のスクリプト](BOOTSTRAP.md#disclosure-and-selection)をルートの `globalScriptUrls` に登録します。

カウンターの増減ボタンには `ax-tooltip` を使っています。**UI 部品 → 組み合わせ例 → タスク** では「入力ヘルプ」で `ax-popover` が開き、タスクを追加すると `ax-toast` が表示されます。通知は既定で5秒後に閉じます。ポインターやフォーカスが通知内にある間はタイマーが停止し、外れると再開します。[部品ごとのスクリプトと設定例](BOOTSTRAP.md#tooltips-popovers-and-toasts)を参照してください。

**UI 部品 → 組み合わせ例 → 使い方** では、カルーセル（`ax-carousel`）の左右のボタンまたは矢印キーで項目を選びます。「詳しい手順を見る」を押すと、選択した項目のサイドパネル（`ax-offcanvas`）が開きます。パネル内をスクロールすると、目次（`ax-scrollspy`）とスライドが連動します。Esc キーでパネルを閉じると、元のボタンにフォーカスが戻ります。[スクリプトの登録と使用例](BOOTSTRAP.md#offcanvas-carousel-and-scrollspy)を参照してください。

Demo の **UI 部品**（`/ui`）では、選択欄から部品ごとのサンプルを開けます。初期表示の AxButton（`/ui/button`）では、色、アウトライン、ボタンの状態を比較できます。**組み合わせ例**（`/ui/examples`）ではタスクの追加と優先度による絞り込みを試せます。データはこの画面を離れると消えます。

JavaFX アプリの Gradle 依存関係に `implementation project(':axiora-ui')` を追加します。別プロジェクトでは `./gradle/gradlew repositoryZip` で生成した Maven リポジトリを設定し、`implementation 'io.axiora:axiora-ui:1.0.0'` を追加します。部品の CSS は JAR に含まれ、Bootstrap は不要です。

各部品の Java、HTML、CSS はクラス名と同じフォルダーにまとめます。例えば `libraries/ui/src/main/java/io/axiora/ui/AxDataGrid/` には `AxDataGrid.java`、`ax-data-grid.html`、`ax-data-grid.css` を配置します。

親の Java クラスで部品ごとのパッケージからクラスをインポートし（例 `import io.axiora.ui.AxDataGrid.AxDataGrid;`）、`@Component` の `imports` に登録します。次の例は [CombinedExample.java](../samples/demo/src/main/java/example/axiora/app/pages/controls/CombinedExample/CombinedExample.java) と [combined-example.html](../samples/demo/src/main/java/example/axiora/app/pages/controls/CombinedExample/combined-example.html) の簡略版です。

```java
@Component(
    selector = "app-controls",
    templateUrl = "controls.html",
    imports = { AxButton.class, AxCheckbox.class, AxTextField.class, AxSelect.class, AxTable.class }
)
```

```html
<ax-text-field label="Task" [(value)]="draft"></ax-text-field>
<ax-select label="Priority" [options]="priorities" [(value)]="priority"></ax-select>
<ax-button label="Add" [disabled]="blank()" (action)="add()"></ax-button>
<ax-checkbox label="P1 only" [(checked)]="urgentOnly"></ax-checkbox>
<ax-table caption="Tasks" [columns]="columns()" [rows]="rows()" emptyText="No tasks"></ax-table>
```

入力部品は書き込み可能なシグナルと双方向に接続します。ボタンと入力部品には `[disabled]` を指定できます。`options` と `columns` は `List<String>`、`rows` は列順に並べた `List<List<String>>` です。選択肢には表示名と値が同じ文字列を使います。表は読み取り専用です。更新時は新しいリストを渡します。アクセント色は CSS 変数 `--ax-accent` で変更できます。

#### 選択・日付・ダイアログ・ナビゲーション・編集

Demo の **入力と日付** と **ツリーと表** で試せます。使用するクラスを親の `imports` に追加します。

```html
<ax-tabs [items]="tabs()" [(selected)]="tab"></ax-tabs>
<div [hidden]="tab() != 0">…</div>
<div [hidden]="tab() != 1">
    <ax-radio-button label="Priority" [options]="priorities" [(value)]="level"></ax-radio-button>
    <ax-date-picker label="Due" [(value)]="due"></ax-date-picker>
</div>
<div [hidden]="tab() != 2">
    <ax-tree-view [nodes]="files" [(selected)]="file"></ax-tree-view>
    <ax-data-grid [columns]="gridColumns()" [(rows)]="cities"></ax-data-grid>
    <ax-button label="Reset" (action)="askReset()"></ax-button>
</div>
<ax-dialog title="Reset" message="Discard changes?" [(open)]="confirming" (result)="reset($event)"></ax-dialog>
```

- `AxRadioButton` はグループごとに異なる名前を使います。選択肢は一意な文字列のリストです。
- `AxDatePicker` の値は ISO 形式（例 `2026-12-29`）の文字列で、未選択時は空文字です。曜日は月曜始まりの 7 要素を `[weekdays]` で指定できます。
- `AxTabs` は 0 始まりの選択番号を返します。`[linked]="true"` で各項目に子パネルを対応させます。[AxButton、AxNav、AxTabs、AxModal の Bootstrap 設定](BOOTSTRAP.md#bootstrap-53-runtime)を参照してください。
- `AxTreeView` の `nodes` は `List<AxTreeView.Node>` です。各ノードにはツリー内で一意な ID、表示名、必要に応じて子のリストを渡します。選択値は ID です。
- `AxDialog` は確認で true、キャンセルで false を通知します。フォーカス管理と Esc キーを有効にするにはルートの `globalScriptUrls` に `"/io/axiora/ui/AxDialog/ax-dialog.js"` を追加します。
- `AxChart` `<ax-chart label="利用者数" [items]="cities()"></ax-chart>` に `List<AxChart.Item>` を渡します。各項目はラベルと符号付き整数の組です。`type` には横棒（既定の `horizontal`）、縦棒（`vertical`）、折れ線（`line`）、円（`pie`）を指定できます。`[type]="type()"` で動的に切り替えられます。円グラフは負の値を含む場合や合計がゼロの場合に `emptyText` を表示します。データがない場合の表示は `emptyText` で指定できます。[使用例](../samples/demo/src/main/java/example/axiora/app/pages/controls/ChartExample/ChartExample.java)。
  横棒・縦棒・折れ線で複数系列を表示するには `[series]="trends()"` に `List<AxChart.Series>` を渡します。各系列に名前と同じ順序のラベルを持つ項目リストを指定します。棒は項目ごとに並び、系列の色はグラフを切り替えても維持されます。全系列を共通の縮尺で描画し、系列未指定時は `items` を使います。
- `AxDataGrid` では列見出しを押すたびに昇順・降順を切り替えます。大文字と小文字を区別せず文字列として比較します。各行は列数と同じ長さの文字列リストです。セルを押して編集し、保存すると `rowsChange` に元の行順の新しいリストを通知します。キャンセル時は変更しません。親が行データを差し替えると編集中の値は破棄されます。`[editable]="false"` で編集を無効にできます。永続化はアプリ側で行います。

### ライフサイクルと後処理

`io.axiora.core` の次のインターフェースを必要に応じて実装します。`AxioraView` では各フックが JavaFX アプリケーションスレッドで同期的に実行されます。

| フック | 呼び出しのタイミング |
| --- | --- |
| `OnChanges.onChanges()` | 初期入力をすべて設定した後に 1 回。既定値と同じでも呼ばれます。入力のバインドがなければ呼ばれません。以後は変更されたバインディングごとに 1 回です。 |
| `OnInit.onInit()` | 初期入力の設定後、自身のテンプレートをバインドする前に 1 回。 |
| `AfterViewInit.afterViewInit()` | DOM のバインドと子ビューの初期化後に 1 回。画面の再描画が完了している保証はありません。 |
| `OnDestroy.onDestroy()` | 削除、ビュー終了、構築後のロールバック時に 1 回。子から先に破棄します。 |

初回は親の初期化 → 子の初期化 → 子ビューの準備完了 → 親ビューの準備完了の順です。入力を更新しても再初期化しません。`*axIf` の分岐を削除するとインスタンスは破棄され、復元時に再作成されます。キー付きの `*axFor` は削除行のみを破棄し、キーなしの場合は更新ごとに全行を作り直します。

テンプレートのリスナー、出力の購読、バインディングのエフェクトは自動で解除されます。アプリ側で取得したリソースは `DestroyRef` を注入し、取得直後に後処理を登録してください。後続の初期化が失敗した場合にも実行されます。

```java
@Component(selector = "app-status", templateUrl = "status.html")
public class Status implements OnInit
{
    @Input
    public final Signal<String> status = signal("");

    private final DestroyRef lifetime;

    public Status(DestroyRef lifetime)
    {
        this.lifetime = lifetime;
    }

    @Override
    public void onInit()
    {
        var effect = Effect.create(() -> System.out.println(status.get()));
        lifetime.onDestroy(effect::close);
    }
}
```

コールバックは登録の逆順で実行されます。インジェクターが生成したプロバイダーは所有スコープ内で `OnDestroy`、未実装なら `AutoCloseable` で解放されます。別名に所有権は移りません。呼び出し側が渡した既存の値は引き続き呼び出し側が管理します。子を削除してもルートサービスは残ります。`Application.stop()` でビューを閉じてください。`DomBinder` を直接使う場合は外部から渡したインジェクターより先にバインダーを閉じます。

### エラー処理

ルートのプロバイダー設定またはビューに渡す既存の値で `ErrorHandler` を指定します。未指定時は標準エラー出力に記録します。

```java
ErrorHandler handler = failure ->
{
    System.err.println(failure.component().getName() + " " + failure.location()
            + " " + failure.operation());
    failure.cause().printStackTrace();
};
var view = new AxioraView(App.class, Map.of(ErrorHandler.class, handler));
```

テンプレート読み込みや同期的な構築の失敗は報告後に再スローします。初回の DOM バインド失敗時は構築途中のツリーを解放し、WebView にエラーを表示します。その後のバインドやイベントの失敗はビューを閉じずに報告します。構造ディレクティブのマウントが失敗した場合は作成途中の DOM を削除します。後処理の一つが実行時例外を投げても残りを続行します。

### テンプレートの診断

`ErrorHandler.Failure.location()` は DOM バインディングやイベントの開始タグについて、クラスパス上のリソースと 1 始まりの行・列を返します。`/io/axiora/core/diagnostics/fragment.html:4:3` は取り込み前のフラグメントの位置です。ローダーが `data-ax-source` に位置を記録するので繰り返しや条件分岐でも座標が残ります。式パーサーの位置は式の先頭からの相対値です。`failure.template()` はコンポーネントが宣言したテンプレートを返します。要素がなければリソースパスを使います。取り込みエラーの例外メッセージには呼び出し元のディレクティブも含まれます。

### 非同期処理

`io.axiora.async` を使ってブロッキング処理を JavaFX アプリケーションスレッドから分離します。`UiExecutor` を注入し、`ui.execute(...)` でコールバックを予約するか、`thenAcceptAsync` や `whenCompleteAsync` に実行先として渡します。処理は必ず `Platform.runLater` でキューに入ります。通常のコールバックはコンポーネントの生存期間を把握できません。

閉じたり再読み込みしたりできるページでは、独立した処理ごとに `AsyncTask<T>` を **1 つ**作成します。ページの `DestroyRef` を注入し、再試行でも同じタスクを使います。実装例は [ユーザー詳細ページ](../samples/demo/src/main/java/example/axiora/app/features/users/detail/UserDetail.java) です。

```java
public final AsyncTask<User> lookup;
private final UserDirectory directory;
private final String id;

public UserDetail(ActivatedRoute route, UserDirectory directory, UiExecutor ui, DestroyRef lifetime)
{
    this.directory = directory;
    id = route.param("id");
    lookup = new AsyncTask<>(ui, lifetime);
}

public void reload()
{
    lookup.start(() -> directory.findByIdAsync(id));
}

public void cancel()
{
    lookup.cancel();
}
```

```html
<p *axIf="lookup.loading">{{ i18n('users.loading') }}</p>
<h2 *axIf="lookup.succeeded">{{ lookup.value.name }}</h2>
<p *axIf="lookup.failed">{{ i18n('users.loadError') }}</p>
<p *axIf="lookup.cancelled">{{ i18n('users.cancelled') }}</p>
<button *axIf="lookup.loading" (click)="cancel()">{{ i18n('users.cancel') }}</button>
<button *axIf="!lookup.loading" (click)="reload()">{{ i18n('users.reload') }}</button>
```

- `start`、`cancel`、`close` は UI スレッドで呼びます。サプライヤーも同じスレッドで動くので、新しい Future をすぐ返してください。タスクがその Future を所有し、必要に応じてキャンセルします。
- `status.get()` は `IDLE` → `LOADING` → `SUCCESS`、`FAILED`、`CANCELLED` のいずれかに遷移します。開始時に以前のデータとエラーを消去します。結果は `value.get()`、ラップを外した例外は `error.get()` で取得します。キャンセルと失敗は区別します。
- 開始するたびに前の要求を無効化します。完了時に UI スレッドで世代を照合し、キュー内の結果やキャンセルできなかった結果による上書きを防ぎます。破棄時は状態を追加通知せず未完了の要求を無効化します。複数回閉じても結果は同じです。
- [UserService](../samples/demo/src/main/java/example/axiora/app/features/users/UserService.java) は UI スレッドで不変のスナップショットを作ります。ワーカーはストレージの遅延を模した 750 ミリ秒の待機後に検索します。ネット接続は不要です。

#### 仮想スレッド

`Background.submit(Callable<T>)` はブロッキング処理ごとに Java 21 の仮想スレッドを 1 本使い、`CompletableFuture<T>` を返します。キャンセルすると割り込みを要求します。結合テストでは仮想スレッドでの実行、待機中の割り込み、JavaFX への結果の受け渡しを確認します。割り込み可能な読み取りに使い、既存の非同期 API があれば優先します。CPU 負荷が高い処理や DB 接続などの限られた資源には別途同時実行数を設定します。割り込みを無視する処理は継続し得るため、ワーカー内で UI 状態を変更しないでください。

### ルーティング

Demo のルート定義は [AppRoutes.java](../samples/demo/src/main/java/example/axiora/app/AppRoutes.java) にあります。ルートコンポーネントに `@Component(routes = AppRoutes.class, ...)` で登録し、ルーティング関連の型は `io.axiora.router` からインポートします。各ページは独自のスタイルとインポートでコンパイルされ、表示中のページだけがインスタンス化されます。

```java
@Routes(
{
    @Route(path = "/", component = Playground.class),
    @Route(path = "/users", component = UserList.class),
    @Route(path = "/users/:id", component = UserDetail.class),
    @Route(path = "**", component = NotFound.class)
})
public class AppRoutes
{
}
```

ルートテンプレートに `<router-outlet>` を 1 つ置きます。ヘッダーやナビゲーションなどの常設部品はその外に置きます。

```html
<app-header></app-header>
<nav>
    <a routerLink="/">Playground</a>
    <a routerLink="/users">Users</a>
</nav>
<router-outlet></router-outlet>
```

- 初期パスは `/` で、`@Routes(initial = "/users", value = { ... })` で変更できます。最初に一致したルートを採用するため、具体的なパスをパラメーター付きのパスより先に置きます。任意の `**` は一致しない要求を元のパスを保ったまま処理します。
- 補間には `routerLink="/users/{{ user.id }}"`、式には `[routerLink]="target()"` を使います。一致したリンクには `aria-current="page"` と `router-link-active` クラスが付きます。
- ページまたはその子に `ActivatedRoute` を注入します。`route.param("id")` はデコード済みのパス要素、`route.params()` は不変のパラメーターマップ、`route.path()` は要求されたパスを返します。[UserDetail.java](../samples/demo/src/main/java/example/axiora/app/features/users/detail/UserDetail.java) を参照してください。
- `Router` を注入すると、アウトレットのマウント後に `router.navigate("/users/42")`、`router.back()`、`router.forward()` を呼べます。戻り値は成否です。テンプレートではリアクティブな `current`、`path`、`canGoBack`、`canGoForward` を参照でき、Java では `.get()` で読み取ります。
- 履歴はビューごとに保持します。戻る・進む操作で遷移先を再作成するため、保持したいデータは共有サービスに置きます。新しい遷移が成功すると進む履歴を破棄します。現在のパスを選んだ場合は同じインスタンスを維持します。
- v1.0.0 はルートのアウトレット 1 つ、同期ガード、クエリやフラグメントを含まないアプリ内絶対パスに対応します。遷移は WebView 内で完結し、外部ページを読み込みません。

#### ナビゲーションガード

未保存の編集がある場合などにページを離れないようにするには `CanDeactivate` を実装し、`canDeactivate(ActivatedRoute destination)` から `false` を返します。遷移先では `@Route` に `guard = UserGuard.class` を設定します。ガードは依存性注入で解決されます。

```java
@Injectable
public class UserGuard implements RouteGuard
{
    @Override
    public boolean canActivate(ActivatedRoute destination)
    {
        String id = destination.param("id");
        return id != null && id.matches("[0-9]+");
    }
}
```

離脱側、遷移先の順にガードを実行します。リンク、プログラムからの遷移、履歴操作のすべてに適用されます。キャンセル時は現在の DOM、コンポーネント、履歴を保持します。遷移先の初期化に失敗するとエラーを報告して候補を破棄し、成功時は前のページの購読とローカルプロバイダーを解放します。[RouterTest.java](../libraries/core/src/test/java/io/axiora/core/RouterTest.java) を参照してください。

### コンポーネント間のデータの受け渡し

[プレイグラウンド画面](../samples/demo/src/main/java/example/axiora/app/pages/playground/Playground.java) は画面遷移後も値を保持するため、ビューのサービスでカウントを共有します。子は `[count]` で現在値を受け取り、`(countChange)` で変更を要求します。次の簡略例では親がローカルのシグナルを使います。

```java
@Component(
    selector = "app-playground",
    templateUrl = "playground.html",
    styleUrl = "playground.css",
    imports =
    {
        Counter.class,
        UserList.class
    }
)
public class Playground
{
    public final Signal<Integer> count = signal(0);
}
```

親テンプレートでは登録した子の `selector` をタグ名に使います。開始タグと終了タグの両方を書き、中身は空にします。

```html
<div class="workspace row g-4 align-items-start">
    <app-counter class="col-12 col-lg-5" [(count)]="count"></app-counter>
    <app-user-list class="col-12 col-lg-7"></app-user-list>
</div>
```

子には public なコンストラクターが 1 つある public 具象クラスを使います。引数は注入可能なサービス、または引数なしです。HTML と CSS はクラスからの相対パスで解決します。子の出現ごとに別のインスタンスを作り、式とイベントハンドラーはそのフィールドとメソッドを参照します。既定ではスタイルの適用範囲は自身のテンプレート内です。

```java
@Component(
    selector = "app-counter",
    imports = io.axiora.ui.AxButton.AxButton.class,
    templateUrl = "counter.html",
    styleUrl = "counter.css"
)
public class Counter
{
    @Input
    public final Signal<Integer> count = signal(0);

    @Output
    public final EventEmitter<Integer> countChange = new EventEmitter<>();

    public final Computed<Integer> doubleCount = computed(() -> count.get() * 2);

    public void increment()
    {
        countChange.emit(count.get() + 1);
    }

    public void decrement()
    {
        countChange.emit(count.get() - 1);
    }

    public void reset()
    {
        countChange.emit(0);
    }
}
```

カウンターのテンプレートは両方の値を表示し、ボタンを Java メソッドに結び付けます。

```html
<p>Count: {{ count() }}</p>
<p>Double: {{ doubleCount() }}</p>
<ax-button label="Increment" (action)="increment()"></ax-button>
<p *axIf="count() > 10">Count is greater than 10.</p>
```

#### コンポーネントの双方向バインディング

`[(count)]="count"` は親シグナルの現在値を子の `count` という名前の `@Input` に渡します。子が `countChange` を発行すると、その値が親のシグナルに書き込まれ、子にも反映されて表示が更新されます。

`[(name)]="target"` には子の入力 `name` と出力 `nameChange` が必要です。別名も使えます。親では書き込み可能な public シグナルのフィールド名を括弧なしで指定します。`[(count)]="total"` は親の `total` に接続します。算出値、ループ変数、`count()` などの式には書き込めません。

独自の検証や変換を加える場合は明示的に記述します。

```html
<app-counter [count]="count()" (countChange)="onCountChange($event)"></app-counter>
```

次の親ハンドラーは省略形と同じ動作をします。

```java
public void onCountChange(int value)
{
    count.set(value);
}
```

#### バインディングの規則

- `io.axiora.core` から `Input`、`Output`、`EventEmitter` をインポートします。各バインディングは public インスタンスフィールドとして一度だけ初期化し、参照を final にします。
- `Signal<T>` に `@Input` を付けます。角括弧付きの入力は親のコンテキストで式を評価し、シグナルの変化を追跡します。文字列では `label="Count"` や `label="Row {{ $index }}"` も使えます。未接続の入力は初期値を保ちます。子のシグナルだけを変更しても親は更新されません。
- `EventEmitter<T>` に `@Output` を付け、JavaFX アプリケーションスレッドで `emit(value)` を呼びます。親のハンドラーは同期実行され、`$event` やループ内の `$index` などのローカル変数を使えます。
- 既定の名前はフィールド名です。`@Input("initialValue")` や `@Output("selected")` で別名を公開できます。HTML のバインディング名は大文字と小文字を区別せず、Java の式とハンドラー名は区別します。
- `*axIf` や `*axFor` でインスタンスが DOM から外れたとき、またはビュー終了時に入出力の購読を解除します。

### サービスと依存性注入

ルートクラスを Axiora に渡すと、ツリー全体でコンストラクター注入を使えます。

```java
axiora = new AxioraView(App.class);
```

ビューごとに独立したルートインジェクターがあります。サービスは必要になった時点で作成し、コンストラクターの引数を再帰的に解決します。具象サービスは `@Injectable` と 1 つの public コンストラクターを持つ public クラスにします。明示的なプロバイダーがなければビュー内で共有します。既存のルートオブジェクトを渡す場合は呼び出し側で依存先も構築します。

#### 同じ型の複数の値を注入する

キーごとに `io.axiora.core.InjectionToken<T>` を直接継承する Java インターフェースを定義します。`T` は値の型です。インターフェースのクラスリテラルが識別子になります。Demo の [Header.java](../samples/demo/src/main/java/example/axiora/app/layout/header/Header.java) は文字列用のキーを 2 つ宣言しています。

```java
public interface AppName extends InjectionToken<String>
{
}

public interface Subtitle extends InjectionToken<String>
{
}
```

各キーをコンポーネントの `providers` 配列に登録します。入れ子のインターフェースはアノテーション内で外側のクラス名を付けて指定します。

```java
providers =
{
    @Provider(provide = Header.AppName.class, useValue = "Axiora"),
    @Provider(provide = Header.Subtitle.class, useValue = "header.subtitle")
}
```

コンストラクター引数に `io.axiora.core.Inject` を付けてキーを選びます。引数名は解決に影響しません。

```java
public Header(
        @Self @Inject(AppName.class) String name,
        @Self @Inject(Subtitle.class) String subtitle,
        I18n messages)
{
    this.messages = messages;
    japanese = computed(() -> messages.getLocale().getLanguage().equals("ja"));
    title = signal(name);
    this.subtitle = subtitle;
}
```

- コンポーネント、サービス、ファクトリーのコンストラクターで `@Inject` を使えます。未指定時は宣言されたクラスを使います。トークンが見つからない場合に通常の型で再検索することはありません。
- トークンは 4 種類のプロバイダーと実行時の値マップで使えます。ヘッダーを所有するスコープで直接取得するには `injector.getToken(Header.AppName.class)` を使います。
- 子は特定のキーだけを上書きできます。同じスコープでのキーの重複登録はできません。
- プリミティブ引数には `InjectionToken<Integer>` などのボックス型を使います。`List<String>` などの型引数付きの値は実行時に元のクラスだけを検証します。

#### コンストラクターでの検索範囲の指定

アノテーションは `io.axiora.core` からインポートします。特に Optional は `io.axiora.core.Optional` を使います。既定では現在のコンポーネントから祖先へと検索し、最後にビュー内で自動検出されたサービスを確認します。

| 修飾子 | 検索方法 |
|---|---|
| `@Optional` | 検索範囲に該当するプロバイダーがなければ `null` を渡します。 |
| `@Self` | 現在のコンポーネントに登録されたプロバイダーのみを検索します。 |
| `@SkipSelf` | 現在の登録を飛ばして親から検索します。 |
| `@Host` | 現在のコンポーネントと、それをテンプレートに含む親までを検索します。 |
| `@SkipSelf @Host` | 直接の親だけを検索します。 |

例えば自身と直接の親が提供するラベルを両方読み取れます。

```java
public Panel(
        @Self @Inject(Label.class) String label,
        @Optional @SkipSelf @Host @Inject(Label.class) String parentLabel)
{
    this.label = label;
    this.parentLabel = parentLabel;
}
```

ここで `Label` は `InjectionToken<String>` を継承します。自身のラベルは必ず登録します。親が未登録なら祖父母に登録があっても `parentLabel` は null です。

- プロバイダーの有無にかかわらず各コンポーネントが検索の境界になります。ルートに親はありません。明示的なルートプロバイダーと実行時の値はルートのローカル登録です。
- `@Host` や `@Self` で範囲を限定すると、自動検出されたビューサービスは検索されません。必要なサービスはそのスコープに登録します。
- サービスやファクトリーのコンストラクター引数にも指定できます。検索はプロバイダーを所有するコンポーネントから始まります。
- `@Optional` は有効な検索指定と併用できます。依存先が存在しない可能性があれば `Integer` など null を受け取れる参照型にします。型の不整合、循環依存、登録済みプロバイダー内のエラーは失敗になります。
- `@Self` と `@SkipSelf` または `@Host` の併用はできません。

#### インターフェースのプロバイダー

Demo の [UserDirectory.java](../samples/demo/src/main/java/example/axiora/app/features/users/UserDirectory.java) で定義したインターフェースを `@Injectable` 付きの `UserService` が実装します。親コンポーネントで `io.axiora.core.Provider` を使い、対応を登録します。

```java
providers =
{
    @Provider(provide = UserDirectory.class, useExisting = UserService.class)
}
```

コンポーネントやサービスのコンストラクターで `UserDirectory` を要求します。Demo は `useExisting` により `UserDirectory` と `UserService` で同じインスタンスを返します。サービスは `imports` に含めません。

#### プロバイダーの指定方法

プロバイダーごとに 1 つ選びます。省略時は具象クラス自身を提供します。

| 指定 | 動作 |
|---|---|
| `useClass` | 注入可能な実装を生成し、要求キーでキャッシュします。実装を別途登録すると別インスタンスが作られる場合があります。 |
| `useExisting` | 宣言スコープ内の別のキーを解決し、そのインスタンスを共有します。 |
| `useValue` | リテラルを 1 つ指定し、文字列を宣言型に変換します。 |
| `useFactory` | ファクトリーのコンストラクター引数を注入し、初回に `get()` を呼んで結果を宣言スコープに保存します。 |

次の例ではコンポーネント専用の時計を作成します。`java.time.Clock`、`java.time.ZoneId`、`java.util.function.Supplier` をインポートしてください。

```java
providers =
{
    @Provider(provide = String.class, useValue = "Asia/Tokyo"),
    @Provider(provide = Clock.class, useFactory = ClockFactory.class)
}
```

```java
public record ClockFactory(String zone) implements Supplier<Clock>
{
    @Override
    public Clock get()
    {
        return Clock.system(ZoneId.of(zone));
    }
}
```

ファクトリーは public コンストラクターが 1 つの public 具象クラスで `Supplier<T>` を実装します。ファクトリーと結果に `@Injectable` は不要です。結果は null 以外で、キーの型に代入可能である必要があります。

アノテーションの値は空文字を含む文字列リテラルです。文字列、プリミティブ型、そのボックス型、定数名による列挙型に対応します。`int` 引数には `@Provider(provide = int.class, useValue = "12")` を使います。`@Inject` がなければ正確な引数型がキーとなり、`Integer.class` と `int.class` は区別されます。

既存オブジェクトを実行時に渡すにはビューのコンストラクターにマップを指定します。オブジェクトの同一性は保持されます。ルートのプロバイダーに同じキーを重複登録しないでください。

```java
Clock clock = Clock.systemUTC();
axiora = new AxioraView(App.class, Map.of(Clock.class, clock));
```

ヘッドレステストには `Injector.forRoot(App.class, Map.of(Clock.class, clock))` を使います。上書き、キャッシュ、循環検出の例は [ProviderStrategyTest.java](../libraries/core/src/test/java/io/axiora/core/ProviderStrategyTest.java) にあります。

#### コンポーネントのスコープ

- ルートのプロバイダーはビュー全体で、子のプロバイダーはそのインスタンスと子孫で共有します。独自のプロバイダーを持つ兄弟は別々の状態を持ちます。再マウント時には新しいローカルスコープが作られます。
- 最も近い登録が優先されます。例えばテスト用の実装が対象インターフェースを実装し `@Injectable` を持つ場合、`@Provider(provide = UserDirectory.class, useClass = FakeUserService.class)` でルートの登録を上書きできます。
- `@Provider(provide = EditorService.class)` でコンポーネントごとにサービスを持たせます。依存先はサービスの所有スコープで解決されるため、ローカルな上書きを利用する側のサービスも同じ場所に登録します。
- 同一コンポーネント内のキー重複、互換性のない実装、インターフェース用プロバイダーの欠落、循環依存はエラーとして報告されます。

Demo の [UserService.java](../samples/demo/src/main/java/example/axiora/app/features/users/UserService.java) はサンプルデータ、名前検証、ID の採番、リスト変更を管理します。更新ごとに不変のスナップショットへ置き換えます。各コンポーネントは算出値からリストと件数を読み、入力途中の値を個別に保持します。

### リストと双方向バインディング

ユーザー一覧はコンストラクターでサービスを受け取ります。サービスが名前を受理した場合だけ入力欄をクリアします。

```java
private final UserDirectory directory;
public final FormControl<String> name = new FormControl<>("", Validators.required());
public final FormGroup form = new FormGroup(name);
public final Signal<String> newUser = name.value;
public final Computed<List<User>> users;
public final Computed<Integer> userCount;

public UserList(UserDirectory directory)
{
    this.directory = directory;
    users = directory.users();
    userCount = directory.userCount();
}

public void addUser()
{
    if (form.validate() && directory.addUser(newUser.get()))
    {
        form.reset();
    }
}
```

```html
<form novalidate (submit)="addUser()">
    <input type="text" [(axModel)]="name" aria-describedby="name-error">
    <span id="name-error" role="alert">
        <span *axIf="name.touched && name.invalid">{{ i18n('users.required') }}</span>
    </span>
    <button type="submit" [disabled]="form.invalid">{{ i18n('users.add') }}</button>
</form>

<ul>
    <li *axFor="let user of users(); track user.id">
        {{ user.name }}
        <button (click)="removeUser(user)">Delete</button>
    </li>
</ul>

<p *axIf="users().isEmpty()">No users found.</p>
```

全体の実装は [UserList.java](../samples/demo/src/main/java/example/axiora/app/features/users/list/UserList.java) と [user-list.html](../samples/demo/src/main/java/example/axiora/app/features/users/list/user-list.html) を参照してください。各 `User` は Java のレコードです。

### 型付きフォームと入力検証

`[(axModel)]` を `Signal<T>` または `FormControl<T>` 型の public フィールドに結び付けます。シグナルでは従来の双方向バインディング API を使えます。Java とテンプレートで検証や操作状態を扱うには `io.axiora.forms` の `FormControl` を使います。

| 要素 | Java の型 | 変換規則 |
| --- | --- | --- |
| text、email、password、search、tel、url | `String` | 空文字も含めて入力を保持します。 |
| number | `Integer`、`Long`、`Short`、`Byte`、`Float`、`Double`、`BigDecimal` | 空欄は `null` です。整数型には範囲内の整数のみ指定できます。不正な入力では直前の値を保持し、エラーキー `number` を設定します。 |
| チェックボックス | `Boolean` | チェック状態を使い、null は未選択で表示します。 |
| 単一選択 | `String` または対応する数値型 | 選択肢の値を使います。空の選択肢は空文字、数値の場合は `null` です。 |

```java
public final FormControl<Integer> age = new FormControl<>(null, Validators.required(),
        Validators.min(18), Validators.max(120));
public final FormControl<Boolean> accepted = new FormControl<>(false, Validators.required());
public final FormControl<String> code = new FormControl<>("", Validators.required(),
        Validators.minLength(2), Validators.maxLength(8), Validators.pattern("[A-Z]+"),
        Validators.custom("reserved", text -> !"ADMIN".equals(text)));
public final FormControl<Integer> department = new FormControl<>(null);
public final FormGroup registration = new FormGroup(age, accepted, code, department);
```

```html
<input type="number" [(axModel)]="age">
<input type="checkbox" [(axModel)]="accepted">
<input type="text" [(axModel)]="code">
<select [(axModel)]="department">
    <option value="">Choose a department</option>
    <option value="1">Engineering</option>
    <option value="2">Sales</option>
</select>
```

- Java でバリデーターを宣言するか、静的な HTML 属性 `required`、`minlength`、`maxlength`、`pattern`、`min`、`max` を指定します。属性の規則はマウント中に適用されます。送信時のフィードバックを Axiora に任せるにはフォームに `novalidate` を指定します。
- `required` は null、空白のみの文字列、未選択のチェックボックスを拒否します。長さとパターンの規則は空文字を無視します。パターンは Java の全文一致で、数値の上下限は境界を含みます。独自の検証はエラーキー、成功時は `null` を返します。`Validators.custom(key, predicate)` は述語が偽ならキーを返します。
- `field.error` は変換エラーを優先して最初のエラーキーを返します。テンプレートでは `field.valid`、`field.invalid`、`field.dirty`、`field.touched`、Java では `.get()` で状態を読み取ります。
- ユーザーの編集で `dirty`、フォーカスを外すと `touched` になります。`field.set(value)` による変更では編集済みになりません。`field.reset()` は初期値に戻し、操作状態を消去します。要素には `ax-valid` または `ax-invalid` と、状態に応じて `ax-dirty`、`ax-touched`、`aria-invalid` が付きます。
- `FormGroup` は全項目が有効なら有効です。いずれかが編集済み・操作済みならグループにも反映されます。送信時に `form.validate()` で全項目を操作済みにして検証し、処理成功後に `form.reset()` を呼びます。[デモフォーム](../samples/demo/src/main/java/example/axiora/app/features/users/list/user-list.html) は日英両方のメッセージに対応します。

### キー付きリストの更新

`*axFor="let user of users(); track user.id"` では安定して一意で null でないキーを使います。比較は Java の等価性とハッシュコードに基づきます。同じキーの行は DOM ノードとコンポーネントを保持し、更新後のデータと `$index` がバインディングとハンドラーに反映されます。削除時に行のリソースを解放します。末尾への追加では既存の入力と選択範囲を保持します。

キーの重複や null はリスト変更前に `ErrorHandler` へ報告し、次の正常な更新で復旧できます。`track` を省略すると毎回全行を再作成します。どちらも `Iterable` を受け付け、`null` は空リストとして扱います。

### 算出値のキャッシュ

`computed(() -> ...)` は遅延評価し、`null` も含めて結果を保存します。読み取り時に前回使用したシグナルのバージョンを確認し、依存先が変わっていれば再計算します。入れ子の計算ではキャッシュ利用時も外側のエフェクトに依存関係を伝えます。条件分岐では再評価後に使わなくなった分岐の追跡をやめます。

計算に副作用を持たせないでください。シグナルを読まない計算はキャッシュされ続けます。変化するデータはシグナルの更新と不変のスナップショットで扱います。失敗した計算は次の読み取りで再試行できます。

## 5. v1.0.0 の機能

| 構文・API | 説明 |
|---|---|
| `InjectionToken<T>` | 型 `T` の依存先を識別するキーを定義 |
| `@Inject(Key.class)` | コンストラクター引数のトークンを選択 |
| `@Provider` | コンポーネントのスコープでサービスを登録し、インターフェースに実装を割り当てる |
| `@Injectable` | ビュー内でサービスをコンストラクター注入の対象にする |
| `@Component` | Java クラスに HTML と CSS を関連付ける |
| `[(count)]="count"` | 子の入力と変更イベントを親のシグナルに接続 |
| `[count]="count()"` | 親の式の値を子の入力に渡す |
| `(countChange)="onCountChange($event)"` | 子の出力を親のメソッドに渡す |
| `signal(initial)` | リアクティブな値を作成 |
| `computed(() -> ...)` | 依存先が変わるまで算出値をキャッシュ |
| `Effect.create(...)` | シグナルへの依存を追跡し、変更時に処理を再実行 |
| `{{ expression }}` | テキストや通常の属性に値を埋め込む |
| `(click)="method()"` | 戻り値が `void` の public Java メソッドを呼ぶ |
| `(submit)="method()"` | Java ハンドラーを呼び、既定のフォーム送信を抑止 |
| `[disabled]="condition"` | 真偽値属性を切り替える |
| `[class.active]="condition"` | CSS クラスを追加・削除 |
| `[attr.title]="value"` | HTML 属性を更新 |
| `*axModel="name"` または `[(axModel)]="name"` | 文字列、数値、チェックボックス、単一選択を型付きシグナルまたはフォームコントロールに接続 |
| `*axIf="condition"` | 条件に応じて DOM ノードを生成・削除 |
| `*axFor="let user of users()"` | `Iterable` の各要素を描画し、0 始まりの `$index` を公開 |
| `user.name` | レコードの構成要素または public フィールドを参照 |

### 国際化（i18n）

Demo のヘッダーにある **English** と **日本語** で、画面を再読み込みせずに言語を切り替えられます。システムの表示言語が日本語なら日本語、それ以外は英語で起動します。ウィンドウタイトル、文書の言語、翻訳文、アクセシビリティ用ラベルが選択に従います。ロケールはビューごとに独立しています。

#### HTML の翻訳

Demo はテキストと属性で `{{ i18n(...) }}` を使い、翻訳文をメッセージファイルに集約しています。

```html
<h1>{{ i18n('app.title') }}</h1>
<input placeholder="{{ i18n('users.placeholder') }}">
<p>{{ i18n('users.preview', newUser()) }}</p>
<button aria-label="{{ i18n('users.deleteLabel', user.name) }}">
    {{ i18n('users.delete') }}
</button>
```

キーの後の引数が `{0}`、`{1}` 以降に対応します。翻訳がなければキーを表示します。ヘッダーの `{{ i18n(subtitle) }}` は依存性注入で受け取ったキーを使います。

#### HTML に代替テキストを指定する

テンプレート内に代替テキストを持たせる場合は属性で翻訳対象を指定できます。

- テキストだけの要素には `i18n="@@key"` または `i18n="key"` を使います。`i18n` 単独なら前後の空白を除いた原文がキーです。`@@` の前の説明は任意です。入れ子のマークアップがある場合はテキストごとに span で囲みます。
- 属性には `i18n-placeholder`、`i18n-title`、`i18n-alt`、`i18n-label`、`i18n-aria-label` を使います。ARIA 属性 `aria-description`、`aria-valuetext`、`aria-roledescription` にも対応します。
- 対象の文や属性内の補間は出現順に位置引数となります。翻訳文では `{0}`、`{1}` などを使い、順序を変更できます。値はテキストとして描画されるため、名前にマークアップを含めても要素は生成されません。

#### メッセージファイル

既定のバンドルは `i18n.messages` です。英語は [messages_en.properties](../samples/demo/src/main/resources/i18n/messages_en.properties)、日本語は [messages_ja.properties](../samples/demo/src/main/resources/i18n/messages_ja.properties) に UTF-8 で保存します。

```properties
users.title=ユーザー一覧
users.placeholder=名前を入力
users.preview=プレビュー：{0}
users.delete=削除
users.deleteLabel={0} を削除
```

選択された地域と言語を確認し、キーがない場合や未対応のロケールでは英語を使います。それでも見つからない場合、属性指定では補間後の元の HTML テキストや属性を保ち、直接呼び出しではキーを返します。引数付きメッセージは Java の `MessageFormat` 形式です。アポストロフィを文字として使う場合は 2 つ重ねます。

#### Java API

コンストラクターに `io.axiora.i18n.I18n` を注入するかビューから取得します。ロケールは JavaFX アプリケーションスレッドで変更します。

```java
I18n messages = axiora.i18n();
messages.setLocale(Locale.JAPANESE);
String preview = messages.translate("users.preview", "Alex");
```

フランス語を追加するには `samples/demo/src/main/resources/i18n/messages_fr.properties` を作り、`setLanguage('fr')` を呼ぶ選択肢を追加し、Demo の起動時と言語選択時の処理にフランス語を含めます。フレームワークの変更は不要です。

別のバンドルを使うにはビューの構築時にインスタンスを渡します。

```java
I18n messages = I18n.of("translations.labels", Locale.ENGLISH);
AxioraView view = new AxioraView(App.class, Map.of(I18n.class, messages));
```

### デスクトップ版 Demo の Bootstrap

UI ライブラリーの JAR には Popper を含む [Bootstrap 5.3.9 CSS and JavaScript](https://getbootstrap.com/docs/5.3/getting-started/introduction/) と [Bootstrap ライセンス](../libraries/ui/src/main/resources/vendor/bootstrap/LICENSE)、[Popper ライセンス](../libraries/ui/src/main/resources/vendor/bootstrap/POPPER-LICENSE.md) が同梱され、実行時の CDN 接続は不要です。ルートコンポーネントは Bootstrap の後に [styles.css](../samples/demo/src/main/resources/styles.css) を読み込みテーマを上書きします。配布元のファイルは変更せずに使います。

Bootstrap の行に `col-12 col-lg-5` と `col-12 col-lg-7` を配置し、幅が 992 CSS ピクセル未満になると縦に並べます。テンプレートでは `card`、`btn`、`form-control`、`list-group` を直接使えます。Axiora は状態と Java イベントハンドラーを管理し、Bootstrap はデータ属性で指定した動作を処理します。

Demo は [Bootstrap Icons 1.13.1](https://icons.getbootstrap.com/) を全体に読み込みます。任意の部品で `<i class="bi bi-activity" aria-hidden="true"></i>` を使えます。アイコンだけのボタンには翻訳済みの `aria-label` を指定します。スタイルシートは別ファイル [fonts/bootstrap-icons.woff](../samples/demo/src/main/resources/vendor/bootstrap-icons/fonts/bootstrap-icons.woff) を参照します。Axiora はグローバル CSS の WOFF 相対パスを CSS の場所から解決して WebView に渡すため、全アイコンがオフラインで使えます。[MIT ライセンス](../samples/demo/src/main/resources/vendor/bootstrap-icons/LICENSE) も JAR に含まれます。

#### Bootstrap の JavaScript プラグイン

ヘッダーのバージョンボタンで About ダイアログを開きます。カウンターのボタンには独立した `AxTooltip` を使用しています。Bootstrap のツールチップを同じボタンに重ねて設定しないでください。

ルートコンポーネントで `globalScriptUrls` を宣言します。Java のバインディングをマウントする前に、クラスパス上の信頼済みスクリプトを宣言順に 1 回ずつ body の末尾に埋め込みます。子も同じスクリプトを使います。Java オブジェクトはページに公開しません。スクリプト不要の場合は空にします。

Bootstrap のデータ属性を直接使います。次の例は既存の About ダイアログを開くボタンとツールチップを表示するボタンです。

```html
<button type="button" data-bs-toggle="modal" data-bs-target="#about-axiora">
    {{ i18n('about.title') }}
</button>
<button type="button" data-bs-toggle="tooltip" data-bs-title="{{ i18n('counter.increment') }}">
    +
</button>
```

モーダルの閉じるボタンには `data-bs-dismiss="modal"` を付けます。Demo の [bootstrap-init.js](../samples/demo/src/main/resources/bootstrap-init.js) はツールチップとポップオーバーを初期化し、`data-bs-title` や `data-bs-content` の変更時に更新し、対象が DOM から外れたら破棄します。翻訳ラベルや `*axIf`、`*axFor` で生成した要素にも対応します。他のプラグインで初期化が必要な場合はバンドルの後に初期化用スクリプトを指定します。

### コンポーネントのスタイルのカプセル化

既定値は `encapsulation = ViewEncapsulation.EMULATED` です。クラスごとにスコープを割り当て、テンプレート内の要素に合うよう CSS セレクターを書き換えます。同じクラスの全インスタンスがスタイルを共有し、`*axIf` と `*axFor` で複製されたノードにもスコープが残ります。

次の `counter.css` の規則は `<app-counter>` ホストとそのボタンに適用され、ユーザー一覧や子コンポーネント内部のボタンには適用されません。

```css
:host
{
    display: block;
}

:host(.compact) button
{
    padding: 4px;
}

button:hover
{
    background: #ecf5f3;
}
```

- ホスト要素には `:host`、条件付きの規則には `:host(.compact)` を使います。引数には複合セレクターを 1 つだけ指定します。
- 親から子のホストを指定できます。子の内部要素には独自のスコープがあり、継承プロパティや CSS カスタムプロパティは DOM を通じて伝わります。
- ルートで `globalStyleUrls` を指定すると、各コンポーネントの CSS より先に共通 CSS を順に読み込みます。単一ファイル用の `globalStyleUrl` も使えます。両方を指定した場合は共通 CSS の最後に単一ファイルを読み込みます。重複パスは 1 回だけ読み込みます。
- 全体に適用する場合はそのコンポーネントに `encapsulation = ViewEncapsulation.NONE` を設定します。モード指定時は `io.axiora.core.ViewEncapsulation` をインポートします。
- `styleUrl`、取り込んだフラグメントの CSS、インラインの `<style>` が対象です。`@media`、`@supports` などの条件は維持されます。セレクターは入れ子にせず、グローバルなキーフレーム名とフォント名は重複を避けます。CSS のインポートは共通 CSS に置きます。

### HTML フラグメントとスタイルシート

`<!-- ax-include note.html -->` を単独の行に書くと、読み込み時にその行をファイルの内容で置き換えます。同じディレクトリかその下のファイルを指定します。入れ子にでき、パスはそれぞれの記述元からの相対パスです。

フラグメントは親の Java インスタンスを共有します。独立した状態が必要なら子コンポーネントを使います。

`note.html` の隣に `note.css` を置くと `ax-include` が自動で読み込みます。CSS は任意です。`@Component.styleUrl` の後に、各フラグメントの CSS を初出順に 1 回ずつ読み込みます。カプセル化は所有コンポーネントの設定に従います。

### テンプレート式

小さな Java インタープリターが JavaScript の `eval` を使わずに式を評価します。識別子、シグナルと算出値、レコードのプロパティ、文字列、数値、真偽値、`null`、比較、論理演算、`List` と `String` の一部のメソッドに対応します。

イベント式はテンプレートを所有するコンポーネントの public な `void` メソッドを呼びます。引数も渡せます。

## 6. 内部構成

```text
HTML Template / CSS
    │
TemplateCompiler
    │  Angular 形式の属性を data-ax-* に正規化
    ▼
JavaFX WebView / WebEngine
    │  W3C DOM API
    ▼
DomBinder ─────── Expressions / BindingContext
    │
    ├── Event listener ──→ Java Component method
    │                             │
    └── Effect ←──── Signal / Computed
           │
           └── 変更に関係する DOM ノードを更新
```

JavaFX WebView のブラウザーエンジンが UI を描画します。

## 7. テスト

プロジェクトルートで実行します。Windows では `gradle\gradlew.bat` を使います。

```bash
./gradle/gradlew test
./gradle/gradlew :axiora-core:coreSmoke
```

`./gradle/gradlew :samples:demo:asyncSmoke` は JavaFX でユーザー詳細画面の検索、キャンセル、再試行、失敗、翻訳を検証します。

GUI 環境で `./gradle/gradlew :axiora-javafx:formsSmoke` を実行し、実際の WebView のフォームイベント、変換、検証、リセット、後処理を確認します。`./gradle/gradlew :axiora-javafx:keyedFocusSmoke` は 1,000 行のリストへの追加時にフォーカス、入力文字列、選択範囲が保たれることを検証します。

JUnit は古い要求の完了、処理中の破棄、割り込み、キー付き行の同一性、算出値キャッシュ、ライフサイクル順、マウント失敗、解放、エラー報告、サービスの生存期間、コンストラクター注入、ユーザー管理、シグナルの依存追跡、テンプレート正規化、式解析、ハンドラー解決、コンポーネント読み込みを検証します。`CoreSmoke` は JDK の W3C DOM 実装を使い、WebView を起動せずに実行できます。

### コンポーネントのテスト用フィクスチャ

Gradle のテスト用フィクスチャはランタイムと別に配布します。テスト側の依存関係に `testImplementation testFixtures(project(':axiora-javafx'))` を追加し、`io.axiora.core.ComponentFixture` をインポートします。プロセスごとに JavaFX を一度起動し、テストスレッドから操作し、全テスト終了時に `Platform.exit()` を呼びます。

```java
Platform.startup(() -> Platform.setImplicitExit(false));
try
{
    var users = new UserService();
    users.clearUsers();
    try (var page = ComponentFixture.mount(App.class, Map.of(UserDirectory.class, users)))
    {
        page.click("button[lang=en]");
        page.assertText("h1", "Component playground");
        page.input("#new-user", "Morgan");
        page.dispatch(".users form", "submit");
        page.assertText(".users .name", "Morgan");
        page.assertAttribute("html", "lang", "en");
    }
}
finally
{
    Platform.exit();
}
```

フィクスチャの生存中はルートの登録を上書きできます。子の登録は引き続き優先されます。渡したオブジェクトはテスト側で管理します。フィクスチャはビューとステージを閉じ、未処理のエラーをアサーション失敗として報告します。UI スレッド上のコントローラー操作には `page.update(controller -> ...)`、WebKit の確認には `page.evaluate(...)`、タイムアウト 10 秒の非同期検証には `page.await(description, condition)` を使います。

### デスクトップの自動検証

GUI 環境で `./gradle/gradlew desktopCheck` を実行すると JavaFX の 4 項目を検証します。描画だけなら `./gradle/gradlew :samples:demo:renderingSmoke` を実行します。入力途中の言語切り替え、プロバイダーの分離、ローカルの Bootstrap スタイル、アイコンフォント、About モーダル、翻訳ツールチップを検証します。モーダルでは Bootstrap の完了イベントを待ちます。依存関係のキャッシュ後は `--offline` でリポジトリに接続せずに実行できます。

### 開発ツールの評価

コンポーネント生成タスクは既存クラスを変更せずにパッケージ構成、ファイル名、ヘッダー、セレクターを統一します。アプリ固有の登録は開発者が行います。

ホットリロードは設計段階です。Axiora はフラグメントを展開し、スタイルの範囲を決めてから単一の HTML 文書を読み込みます。WebView の置き換えではインジェクター、履歴、入力途中の値、非同期タスクが再作成されます。今後は CSS の更新から始め、スコープの安定性を確認し、テンプレート変更時の状態移行と後処理を定義する予定です。現時点ではリソース編集後に Demo を再起動してください。

### デスクトップでの動作確認

名前を入力したまま英語と日本語を切り替えます。タイトルとラベルが変わり、入力内容とカウンターが保持されることを確認します。

1. **+**、**−**、**Reset** を押し、**Current count** と **Double count** が正しく変わることを確認します。
2. 11 まで増やすとメッセージが表示され、10 以下に戻すと消えることを確認します。
3. 名前を入力してプレビューが更新され、**Add user** が有効になることを確認します。
4. **Add user** を押すか Enter キーで 1 件追加し、入力欄が空になることを確認します。
5. **Delete** で 1 人、**Clear all** で残りを削除し、空の一覧を示すメッセージを確認します。
6. ユーザーを追加し、名前を押して詳細画面で ID を確認します。戻る・進むで両画面を行き来し、ヘッダー、言語、カウントが保たれることを確認します。
7. 詳細画面で **Reload**、**Cancel**、**Try again** を順に押します。一覧に戻ってそのユーザーを削除し、詳細画面に戻って該当ユーザーがいない旨のメッセージを確認します。

### 初期プロトタイプの検証

- 初期ビルドでは JavaFX 固有の `AxioraView` と `Main` を除き、JDK 21 でコアと `App` をコンパイルしました。
- W3C DOM のスモークテストでテンプレート正規化、シグナル、算出値、補間、プロパティバインディング、`axIf`、`axFor`、Java DOM イベント、購読解除を確認しました。
- 初期環境には Gradle と JavaFX がなかったため、Gradle による全体ビルド、JUnit、`axModel` を含むデスクトップ動作は当時の検証対象外でした。

## 8. 現在の制約と今後の課題

- 子のセレクターは `app-counter` のように小文字でハイフンを含めます。循環インポートには対応していません。
- シグナルの更新は JavaFX アプリケーションスレッドで行います。バックグラウンド処理の結果には `UiExecutor` またはコンポーネントが所有する `AsyncTask` を使います。
- select のバインディングは単一選択に対応します。属性による検証ではマウント時に静的な制約を読み取ります。
- コンパイラーは Angular 形式の構文の一部に対応します。今後の候補にはホットリロードと JCEF レンダラーがあります。
- アプリに同梱した信頼できる HTML と CSS のみを使い、外部やユーザー提供の HTML を直接読み込まないでください。
- 再配布前に [MIT ライセンス](../LICENSE)と[名称に関する確認事項](RELEASE.md#platform-and-name-review)を参照してください。
