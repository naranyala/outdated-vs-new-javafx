# Drag-and-Drop Kanban Board — Development Roadmap

A staged plan for growing this example without losing its focus: a small, understandable JavaFX board with a testable domain model. Keep the model independent of JavaFX, preserve task identity across moves, and prioritize safe everyday board operations over speculative features.

## Current baseline

- [x] **Runtime verification:** `mvn test` passes (3 tests), and the JavaFX app launched and remained running in a GUI smoke test.
- [ ] **Add a repeatable UI smoke checklist or UI test:** cover adding, editing, moving (drag and keyboard alternative), and deleting a task, including canceling deletion.
- [ ] **Improve small-window behavior:** verify lane/card controls remain reachable at narrow window sizes and document expected horizontal scrolling.

- [x] Three fixed workflow columns with sample cards.
- [x] Add, rename, and delete tasks; validate nonblank titles.
- [x] Drag tasks between columns while preserving task IDs.
- [x] Provide a dialog-based alternative to dragging for moving tasks by keyboard.
- [x] Highlight a lane while a card is dragged over it.
- [x] Confirm before deleting a task.
- [x] Unit-test core model movement, rename/delete, validation, and unknown IDs.

## Phase 1 — Make board interactions dependable

- [ ] Add tests for moving within the same lane, maintaining ordering, and ensuring a task appears in exactly one column.
- [ ] Define and implement task ordering on drop (before/after a target card, append to lane, or another explicit policy).
- [ ] Support keyboard-based reordering and movement without opening a pointer-only interaction.
- [ ] Improve drag feedback with a card preview, insertion marker, and clear invalid-drop behavior.
- [ ] Add undo for accidental deletion or provide a less disruptive recovery workflow.
- [ ] Handle large task titles and narrow windows without controls becoming unusable.

**Phase exit:** mouse and keyboard users can move tasks predictably, with visible feedback and recoverable destructive actions.

## Phase 2 — Persistence and board lifecycle

- [ ] Define a small, documented, versioned board format using stable task IDs and explicit column/order data.
- [ ] Implement save, save as, open, and new-board operations outside the JavaFX view.
- [ ] Validate loaded data (duplicate IDs, invalid columns, blank titles, missing fields) and show actionable errors.
- [ ] Track current path and dirty state; only mark clean after successful saves.
- [ ] Protect unsaved changes when replacing or closing a board.
- [ ] Add codec round-trip, malformed-file, and migration tests before changing the stored format.

**Phase exit:** boards can be safely saved and reopened, and invalid files do not partially replace the active board.

## Phase 3 — Board customization and workflow

- [ ] Allow users to add, rename, reorder, and remove columns after defining what happens to tasks in a removed column.
- [ ] Add task details (description, due date, tags, or assignee) only in response to a concrete workflow need.
- [ ] Support task search/filter and useful empty-column states for larger boards.
- [ ] Add configurable sample/blank startup behavior.
- [ ] Consider multiple boards only after single-board file lifecycle is reliable.

**Phase exit:** board structure supports real workflows while remaining simple to understand and maintain.

## Phase 4 — Accessibility, performance, and polish

- [ ] Verify keyboard navigation, screen-reader names/help, focus visibility, contrast, and scaling with assistive technologies.
- [ ] Test drag/drop and alternative keyboard operations on each supported OS and input device.
- [ ] Add UI workflow tests for creating, moving, renaming, and deleting tasks.
- [ ] Measure rendering and interaction with realistic board sizes before optimizing.
- [ ] Avoid rebuilding the entire board for every change if profiling shows this is costly; keep task state ownership explicit.
- [ ] Make long-running file operations asynchronous if they can block the JavaFX Application Thread.

**Phase exit:** the board remains usable and responsive across supported input modes, platforms, and realistic data sizes.

## Phase 5 — Build and maintenance

- [ ] Document supported JDK, JavaFX, and Maven versions and verify a clean build.
- [ ] Add CI for model tests and application compilation.
- [ ] Document run/test instructions, persistence format, limitations, and screenshots in the example README.
- [ ] Review dependency licenses and update cadence before adding third-party libraries.

## Deliberately defer unless users need them

- Cloud sync, accounts, collaboration, and server services.
- Complex permissions, workflow automation, reporting, or plugin frameworks.
- Database storage or elaborate event-sourcing architecture for a small local board.

Before implementing a deferred feature, write down its user need, privacy and maintenance costs, and a simpler alternative.
