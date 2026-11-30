# Book Drafter — Long-Term Development Roadmap

This roadmap describes a gradual path from the current small drafting demo to a dependable, maintainable desktop writing app. Complete work in small increments, keep the app runnable, and prefer writer-facing value over adding architecture or features for their own sake. Keep the initial Markdown format usable throughout development.

## Current baseline

- [x] **Runtime verification:** fixed Markdown chapter parsing so the blank separator after an `##` heading is not included as a leading newline; `mvn test` passes (7 tests), and the JavaFX app launched and remained running in a GUI smoke test.
- [ ] **Expand codec edge-case coverage:** add round-trip tests for empty chapter bodies, Unicode, Windows line endings, and whitespace at chapter-body boundaries; explicitly document any whitespace the simple Markdown format cannot preserve.
- [ ] **Add UI smoke/workflow coverage:** verify new/open/save/save-as, dirty-state prompts, and chapter editing through UI automation or a repeatable manual checklist.

The app supports a book title, an ordered chapter list, chapter title/body editing, a live word count, Markdown open/save/save-as, current-file tracking, and prompts to protect unsaved edits. The document model is separate from JavaFX controls, and Markdown handling lives in its own codec. JUnit tests cover core model and codec behavior.

## Phase 1 — Correctness and safe drafting

- [x] **Add automated tests.** Test chapter removal rules, title normalization, word counts, immutable chapter snapshots, and Markdown read/write behavior without starting JavaFX.
- [x] **Specify Markdown behavior.** Document heading parsing, ignored text before the first chapter, heading-like prose, and errors for files without chapters.
- [x] **Track document state.** Track the current file and dirty state; only mark clean after a successful open or save.
- [x] **Add Save and Save As.** Save to the current path or choose one; append the Markdown extension when needed and remember the path after success.
- [x] **Protect unsaved work.** Prompt before opening another draft, starting a new draft, or closing; cancel leaves the current draft untouched.
- [ ] **Validate editing behavior.** Decide how blank or duplicate book/chapter titles behave. Keep user input where possible and provide useful feedback rather than silently losing it.

**Phase exit:** partially complete. Save/open and unsaved-change protection are implemented, and model/codec tests were added. Title validation and interactive UI workflow verification remain.

## Phase 2 — Writer workflow and usability

- [ ] Add a clear New Draft action and a starter document with a useful first chapter.
- [ ] Add keyboard shortcuts for common actions (new, open, save, add chapter, remove chapter, and navigation); expose them in menus, tooltips, or a shortcuts dialog.
- [ ] Support chapter reordering and preserve the order in saved files.
- [ ] Improve chapter navigation for long books (selection, search/filter, and reliable focus behavior).
- [ ] Add optional writing goals and a per-chapter or whole-book word-count view; define whether headings count before changing current count semantics.
- [ ] Improve editor comfort with configurable font size, line spacing, and a distraction-reduced mode, while retaining accessible defaults.
- [ ] Confirm destructive actions and make deletion behavior predictable; consider a recoverable delete or undo rather than a one-way action.
- [ ] Add clear empty, loading, saving, and error states where they improve feedback.

**Phase exit:** common drafting and organization workflows are discoverable, keyboard-accessible, and do not require editing Markdown manually.

## Phase 3 — Editing resilience and larger drafts

- [ ] Add undo/redo for chapter operations and text edits. Group typing into sensible undo steps and test boundary cases.
- [ ] Make file operations asynchronous when their duration can freeze the UI. Report progress where useful, allow cancellation where safe, and handle completion/failure on the JavaFX Application Thread.
- [ ] Avoid unnecessary UI rebuilds for large chapter lists; measure before introducing virtualization or more complex state management.
- [ ] Define autosave behavior only after dirty-state and file ownership semantics are reliable. Make recovery files distinguishable from user-authored drafts.
- [ ] Consider periodic backups or crash recovery, with explicit retention and privacy behavior.
- [ ] Test large manuscripts and slow/failing storage to verify responsiveness and data integrity.

**Phase exit:** normal editing remains responsive and recoverable for realistically large drafts, and background work is cancelled or completed safely when the app closes.

## Phase 4 — Durable document format and portability

- [ ] Decide whether Markdown remains the canonical format or whether a structured native format is needed for metadata, stable chapter IDs, notes, and settings.
- [ ] If the format grows, define a versioned schema and migration policy before changing persisted structure.
- [ ] Preserve chapter order, text, Unicode, and line endings consistently. Add fixtures for older files and unusual but valid content.
- [ ] Make import/export behavior explicit; do not imply that the supported Markdown subset handles arbitrary Markdown perfectly.
- [ ] Keep file parsing and serialization independent of JavaFX, and test corrupt, truncated, and unsupported inputs.
- [ ] Define portability expectations for paths, encoding, backups, and application-generated metadata.

**Phase exit:** file compatibility is documented, testable, and deliberate; users can move their work between supported app versions without unexplained loss.

## Phase 5 — Architecture, accessibility, and polish

- [ ] Keep the domain model free of JavaFX dependencies and add model operations at the model/service boundary rather than embedding rules in controls.
- [ ] Split the UI into focused view/controller or view-model units when the current application class becomes difficult to maintain. Avoid introducing FXML, dependency injection, or extra frameworks without a concrete benefit.
- [ ] Review screen-reader names and help, keyboard-only operation, focus order/visibility, contrast, text scaling, and localization-friendly layouts.
- [ ] Test window resizing, high-DPI scaling, and supported operating systems; fix issues found rather than assuming identical rendering everywhere.
- [ ] Use JavaFX CSS for visual styling and keep styling independent from draft content.
- [ ] Centralize actionable error reporting and diagnostic logging without exposing manuscript text unnecessarily.
- [ ] Ensure listeners, bindings, tasks, and executors have clear ownership and shutdown behavior.

**Phase exit:** the UI is understandable with assistive technology and keyboard input, scales acceptably, and the architecture remains easy to change.

## Phase 6 — Build, release, and maintenance

- [ ] Pin and document supported JDK, JavaFX, and Maven versions and verify the project on a clean checkout.
- [ ] Add CI for compilation, tests, and packaging on the supported platform matrix.
- [ ] Define how the app will be distributed (runtime image or platform installers) before promising installation support.
- [ ] Test packaging and launching on each target OS; document updates, data locations, and backup recommendations.
- [ ] Keep the README accurate: screenshots/features, requirements, run/test commands, format limitations, and known issues.
- [ ] Review dependencies, licenses, security updates, and update cadence when adding libraries.

**Phase exit:** another developer can build, test, and package the example from documented instructions, and users know where their drafts live.

## Deliberately defer unless user needs justify them

- Cloud sync, accounts, collaboration, and web services.
- Rich-text editing, embedded media, citations, and advanced publishing pipelines.
- Plugin systems, scripting, database storage, or multi-window architecture.
- AI writing features or external services that transmit manuscript content.

Before taking on a deferred feature, identify the user need, privacy implications, maintenance cost, and a smaller alternative.
