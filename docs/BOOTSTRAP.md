# Bootstrap component coverage

Axiora tracks the 24 categories in the [Bootstrap 5.3 Components navigation](https://getbootstrap.com/docs/5.3/components/alerts/). The UI library bundles Bootstrap 5.3.9. Forms, utilities and layout are separate from this inventory. A Bootstrap class or a plugin used directly by the demo does not count as an Axiora component.

## Available controls

Import the Java class in the parent component's `imports`. Classes are under `io.axiora.ui`. For example, `ax-close-button` maps to `io.axiora.ui.AxCloseButton.AxCloseButton`. Bootstrap CSS supplies the contextual colors. For the modal, linked tab panels and native plugin events, load the [Bootstrap runtime](#bootstrap-53-runtime). Use the eight Bootstrap contextual color names for `variant`.

| Bootstrap category | Axiora selector | Supported behavior |
| --- | --- | --- |
| Alerts | `ax-alert` | Text message, variant, optional dismiss button, translated closeLabel and two-way open state |
| Badge | `ax-badge` | Reactive label, contextual background and pill shape |
| Close button | `ax-close-button` | Accessible label, disabled state and action event |
| Progress | `ax-progress` | One bar, integer value, positive maximum and accessible label. Values clamp to the range and maximum defaults to 100 |
| Spinners | `ax-spinner` | Border spinner, small size, visible status label and reduced motion |

```html
<ax-alert message="Changes saved" variant="success" [dismissible]="true"
          closeLabel="Close" [(open)]="showNotice"></ax-alert>
<ax-badge label="3" variant="primary" [pill]="true"></ax-badge>
<ax-close-button label="Close panel" (action)="closePanel()"></ax-close-button>
<ax-progress label="Files copied" [value]="copied()" [max]="10"></ax-progress>
<ax-spinner label="Loading files" [small]="true"></ax-spinner>
```

The parent supplies a Boolean signal named `showNotice`, an Integer signal named `copied` and a `closePanel()` method. Translate user-facing strings in localized applications.

## Containers and loading placeholders

| Category | Selector | Inputs and behavior |
| --- | --- | --- |
| Card | `ax-card` | Optional `title` and `cardClass`. Set `--ax-card-padding` for custom spacing |
| List group | `ax-list-group` | Accessible `label`, `flush` and `numbered`. Supply list items in the parent template |
| Button group | `ax-button-group` | Localized `label`, `vertical` layout and native fieldset `disabled` state |
| Placeholders | `ax-placeholder` | Integer `width` clamped to 0–100 percent. Animation respects reduced motion and can be disabled with `[animated]="false"` |

Register `AxCard`, `AxListGroup`, `AxButtonGroup`, `AxButton` and `AxPlaceholder` in the parent component. The parent supplies the signals, list items and handlers used below.

```html
<ax-card title="Tasks">
    <ax-placeholder *axIf="loading()" [width]="60"></ax-placeholder>
    <ax-list-group label="Tasks" [flush]="true">
        <li class="list-group-item" *axFor="let task of tasks(); track task.id">{{ task.name }}</li>
    </ax-list-group>
    <ax-button-group label="Task actions" [disabled]="loading()">
        <ax-button label="Refresh" (action)="refresh()"></ax-button>
        <ax-button label="Clear" (action)="clear()"></ax-button>
    </ax-button-group>
</ax-card>
```

The placeholder is decorative. Provide a separate loading status for assistive technology, as in the [user detail template](../samples/demo/src/main/java/example/axiora/app/features/users/detail/user-detail.html).

### Writing a container

Place `data-ax-content` on the final static top-level element of a component template. Axiora appends the caller’s markup inside it after the container’s own children. The caller supplies the bindings, component imports and event handlers. Use one insertion point per template. Place structural directives on the container host or its contents, keeping the insertion point mounted.

## Navigation

| Category | Selector | Inputs and behavior |
| --- | --- | --- |
| Breadcrumb | `ax-breadcrumb` | Supply a navigation `label`, ordered `parents` with unique route paths and the current page’s `current` label. The current page is plain text with `aria-current="page"` |
| Pagination | `ax-pagination` | Bind a one-based `page` and `pageCount`. The control shows up to five page numbers. `pageChange` emits valid user selections. `disabled` disables all buttons |
| Navbar | `ax-navbar` | Place links and actions inside the component. At widths up to 640 CSS pixels, the `toggleLabel` button controls the menu. Bind `[(expanded)]` to share its state |

Register `AxNavbar`, `AxBreadcrumb` and `AxPagination` with the parent. The navbar links and breadcrumb ancestors use Axiora routing. A parent can supply `ancestors` as `List.of(new AxBreadcrumb.Item("Home", "/"))`. For localized links, use a computed list as in [UserDetail](../samples/demo/src/main/java/example/axiora/app/features/users/detail/UserDetail.java).

```html
<ax-navbar label="Main navigation" toggleLabel="Menu">
    <a routerLink="/">Home</a>
    <a routerLink="/users">Users</a>
</ax-navbar>
<ax-breadcrumb label="Breadcrumb" [parents]="ancestors" current="Users"></ax-breadcrumb>
<ax-pagination label="User pages" [(page)]="page" [pageCount]="pageCount()"
               previousLabel="Previous page" nextLabel="Next page"></ax-pagination>
```

The parent slices its own data. When the page count shrinks, the pagination control clamps its displayed page without emitting a selection. Keep the parent page in range when removing data. Zero pages hide the navigation. See [UserList](../samples/demo/src/main/java/example/axiora/app/features/users/list/UserList.java) for an example.

## Disclosure and selection

| Category | Selector | Inputs and behavior |
| --- | --- | --- |
| Collapse | `ax-collapse` | A labeled button toggles projected content. `[(expanded)]` binds visibility. Hidden content stays mounted. `[disabled]` locks the toggle |
| Accordion | `ax-accordion` | Bind `[items]` to a list of `AxAccordion.Item(title, body)` records. Use a third argument of `true` to disable a section. `[(active)]` holds one zero-based index or −1 for all closed |
| Dropdowns | `ax-dropdown` | Bind `[options]` to a list of `AxDropdown.Option(value, label)` records with unique string values. `[(selected)]` holds the value. Pass a third argument of `true` to disable an option or set `[disabled]` on the menu |

Import the controls in the parent. The [task settings example](../samples/demo/src/main/java/example/axiora/app/pages/controls/CombinedExample/CombinedExample.java) shares signals with the task form and translates the guide when the locale changes.

```html
<ax-dropdown label="Priority" [options]="priorityOptions" [(selected)]="priority"></ax-dropdown>
<ax-collapse label="Edit draft" [(expanded)]="editingDraft">
    <ax-text-field label="Task" [(value)]="draft"></ax-text-field>
</ax-collapse>
<ax-accordion [items]="guide()" [(active)]="section"></ax-accordion>
```

Load the scripts for the components in use once through the root component’s `globalScriptUrls`. The demo [App.java](../samples/demo/src/main/java/example/axiora/app/App.java) shows the complete list.

```java
globalScriptUrls = {
    "/io/axiora/ui/AxAccordion/ax-accordion.js",
    "/io/axiora/ui/AxCollapse/ax-collapse.js",
    "/io/axiora/ui/AxDropdown/ax-dropdown.js"
}
```

- Accordion headers support Up, Down, Home and End. Escape closes the focused open section.
- Escape inside a collapse panel closes it and returns focus to its trigger.
- The dropdown supports Up, Down, Home, End, Enter and Space. Selection and Escape return focus to the trigger. Moving focus or clicking outside closes the menu. Disabled options are skipped.

## Tooltips, popovers and toasts

| Category | Selector | Behavior |
| --- | --- | --- |
| Tooltips | `ax-tooltip` | Wrap one focusable control. Hover or focus reveals `text`. Escape hides the description. Existing `aria-describedby` references are preserved |
| Popovers | `ax-popover` | A trigger with a `label` reveals an optional `heading` and a plain-text `message`. Bind `[(open)]` to control visibility. Escape returns focus to the trigger. Clicking or focusing outside dismisses the panel |
| Toasts | `ax-toast` | Bind `[(open)]`, `message` and a translated `closeLabel`. The polite live region announces the message. The close button and automatic dismissal both emit `openChange` |

Register the classes in the parent and include the relevant script paths once in the root component. These components work without the Bootstrap JavaScript plugins.

```java
globalScriptUrls = {
    "/io/axiora/ui/AxTooltip/ax-tooltip.js",
    "/io/axiora/ui/AxPopover/ax-popover.js",
    "/io/axiora/ui/AxToast/ax-toast.js"
}
```

```html
<ax-tooltip text="Add one">
    <ax-button label="+" ariaLabel="Increment" (action)="increment()"></ax-button>
</ax-tooltip>
<ax-popover label="Help" heading="Priority" message="P1 means urgent."></ax-popover>
<ax-toast [(open)]="showNotice" message="Saved" closeLabel="Close"
          [delay]="5000" [revision]="saveCount()"></ax-toast>
```

The toast delay is in milliseconds. Zero disables automatic dismissal. Increment `revision` for a new notification while one is already visible. This restarts the timeout without requiring a second toast. The timer stops during hover or keyboard focus and restarts when both leave. Removing the toast from the document cancels its pending timer.

See the [counter buttons](../samples/demo/src/main/java/example/axiora/app/features/counter/counter.html) and [task controls](../samples/demo/src/main/java/example/axiora/app/pages/controls/CombinedExample/combined-example.html).

## Offcanvas, carousel and scrollspy

| Category | Selector | Inputs and behavior |
| --- | --- | --- |
| Offcanvas | `ax-offcanvas` | Set `title`, `closeLabel` and `placement` (`start` or the default `end`). Bind `[(open)]` and place content inside the panel. The close button, backdrop and Escape dismiss it |
| Carousel | `ax-carousel` | Supply `List<AxCarousel.Slide>` with title and body text. Previous, next, indicators and arrow keys select slides. Set `[wrap]="false"` to stop at either end. Slides advance manually |
| Scrollspy | `ax-scrollspy` | Supply `List<AxScrollspy.Section>` with title and body text. The contents buttons scroll the internal viewport. Scrolling updates the active button and its `aria-current` attribute |

The [Quick guide](../samples/demo/src/main/java/example/axiora/app/pages/controls/CombinedExample/CombinedExample.java) shares one zero-based integer signal between the carousel and scrollspy. Keep both lists in the same order. The selected topic stays in sync even when the panel is closed. The controls clamp out-of-range indices for display and show no items for an empty list.

```html
<ax-carousel label="Quick guide" [items]="slides()" [(active)]="topic"
             previousLabel="Previous slide" nextLabel="Next slide"></ax-carousel>
<ax-button label="Read instructions" (action)="showHelp()"></ax-button>
<ax-offcanvas title="Quick guide" closeLabel="Close" [(open)]="helpOpen">
    <ax-scrollspy label="Contents" [items]="chapters()" [(active)]="topic"></ax-scrollspy>
</ax-offcanvas>
```

In the parent, `showHelp()` sets the Boolean signal `helpOpen` to true. Import the four component classes and register the following scripts once in the root component.

```java
globalScriptUrls = {
    "/io/axiora/ui/AxOffcanvas/ax-offcanvas.js",
    "/io/axiora/ui/AxCarousel/ax-carousel.js",
    "/io/axiora/ui/AxScrollspy/ax-scrollspy.js"
}
```

The drawer moves focus to the close button, confines Tab and Shift+Tab to the panel, and locks page scrolling. Closing it releases the lock and restores focus if the opener is still mounted. The drawer and slides animate only when the user has no reduced-motion preference. Customize the panel width with `--ax-offcanvas-width` and the scrolling area with `--ax-scrollspy-height`.

## Bootstrap 5.3 runtime

Add the following entries to the root component annotation once, keeping the bundle before the adapters. The assets ship in the UI JAR and work offline. Import the Java classes in each component that uses them.

```java
globalStyleUrl = "/vendor/bootstrap/bootstrap.min.css",
globalScriptUrls = {
    "/vendor/bootstrap/bootstrap.bundle.min.js",
    "/io/axiora/ui/AxButton/ax-button.js",
    "/io/axiora/ui/AxModal/ax-modal.js",
    "/io/axiora/ui/AxTabs/ax-tabs.js"
}
```

| Category | Axiora API |
| --- | --- |
| [Buttons](https://getbootstrap.com/docs/5.3/components/buttons/) | `ax-button` renders a button, anchor or input via `tag`. Use the eight contextual variants or `link`, `outline`, `size` (sm/lg), `block`, `nowrap`, `disabled`, `active` and `buttonClass` for custom classes. Use `toggle` with `[(pressed)]` for the Button plugin. |
| [Modal](https://getbootstrap.com/docs/5.3/components/modal/) | `ax-modal` projects children into .modal-content. Use `[(open)]`, data attributes or bootstrap.Modal. Options include `backdrop` (true/false/static), `keyboard`, `focus`, `fade`, `centered`, `scrollable`, `size` (sm/lg/xl), `fullscreen` (always or sm through xxl for responsive modes) and `dialogClass`. Listen for `shown`, `hidden`, `hidePrevented` or native events on .modal. Keep `ax-dialog` for simple confirmations. |
| [Navs & tabs](https://getbootstrap.com/docs/5.3/components/navs-tabs/) | Project links and dropdowns into `ax-nav`. Both controls accept base, tabs, pills or underline variants, `vertical`, `alignment` (start/center/end), `fill` and `justified`. For `ax-tabs`, supply labels, a zero-based selection and optional disabled indices. With `linked`, provide one direct child per label in order. Bootstrap handles arrow keys, Home, End and cancellable tab events. |

```html
<ax-button variant="primary" [outline]="true" [toggle]="true" [(pressed)]="pinned" label="Pin"></ax-button>
<ax-nav variant="underline"><a class="nav-link" href="#settings">Settings</a></ax-nav>
<ax-button label="Open" data-bs-toggle="modal" data-bs-target="#settings"></ax-button>
<ax-modal modalId="settings" labelledBy="settings-title" [(open)]="open" [centered]="true">
    <div class="modal-header"><h2 id="settings-title" class="modal-title">Settings</h2></div>
    <div class="modal-body">
        <ax-tabs [items]="labels" [(selected)]="selected" [linked]="true" [fade]="true">
            <section>General</section>
            <section>Appearance</section>
        </ax-tabs>
    </div>
    <div class="modal-footer"><button class="btn btn-secondary" data-bs-dismiss="modal">Close</button></div>
</ax-modal>
```

Use Boolean signals for `pinned` and `open`, an Integer signal for `selected` and a two-element List of strings for `labels`. Target the rendered button, .modal or [role=tab] when calling the native plugin API.

## Coverage status

All 24 tracked categories have a corresponding control. The UI library provides 35 controls in total.

For each addition, update this inventory and both READMEs, add a working demo with English and Japanese strings, run `./gradle/gradlew build releaseCheck releaseZip`, then run `bash scripts/verify-distribution.sh` with JDK 21 or later. Demo checks should assert the actual rendered control, including its accessible state.
