# Mind Map App TODOs

This list tracks the modernization plan for the minimal JavaFX mind-map example. Keep the app small and prioritize features that make the core create-and-arrange workflow more useful. The goal is to demonstrate applicable practices from the root README, not to adopt every tool or pattern.

## Modernization roadmap

- [x] **Restore compilation and verify launch:** fixed selected-node style-list construction; `mvn package` passes, and the JavaFX app launched and remained running in a GUI smoke test.
- [ ] **Add regression coverage for current interactions:** extract testable mind-map operations and cover root protection, descendant deletion, keyboard navigation, and non-overlapping initial placement.
- [ ] **Handle map reset safely:** confirm before replacing a map once editing/persistence creates user-owned state; currently New mind map immediately discards the current map.
- [ ] **Keep connections visually attached:** replace center-to-center connector endpoints with node-edge anchors and test behavior after drag/resize.

- [x] **UI accessibility baseline:** expose nodes as accessible buttons with names and keyboard-operation help; retain visible focus styling.
- [ ] **Domain model:** move node identity, hierarchy, titles, and editing rules into JavaFX-independent types.
- [ ] **Tests:** add unit tests for domain invariants and editing operations, runnable without starting the JavaFX toolkit.
- [ ] **Responsibility split:** separate the app entry point, editor view, and editing/application actions when the domain model is in place.
- [ ] **Persistence:** add validated, versioned save/load only after the independent model is established.
- [ ] **Canvas usability:** improve dense-map layout and add pan/zoom or fit-to-content based on actual workflow needs.
- [ ] **Verification and docs:** test supported platforms/window scaling and keep build/run/test guidance current.

Current implementation in this pass: the accessibility baseline is implemented; domain extraction and the remaining roadmap items are still pending.

## Core editing

- [x] Add a way to delete the selected node, including a clear policy for its descendants (deleting a node also deletes its descendants; the root is protected).
- [ ] Support undo and redo for adding, moving, renaming, and deleting nodes.
- [x] Add keyboard shortcuts for common actions (child, sibling, rename, and delete are implemented; undo and redo remain).
- [x] Improve topic placement so new nodes do not overlap existing nodes (simple approximate spacing; dense maps still need better layout).
- [x] Allow creating a sibling topic relative to the selected node.
- [x] Make node selection and focus behavior clear for keyboard users (nodes expose accessible names and request focus when selected).

## Canvas interaction

- [ ] Add zoom and pan for maps larger than the visible workspace.
- [ ] Add fit-to-content and center-on-root actions.
- [ ] Keep nodes within navigable canvas bounds and provide scrollbars or panning as needed.
- [ ] Improve connector routing and anchor connections to node edges instead of centers.
- [x] Support selecting a node with the keyboard and moving it with keyboard controls (arrows navigate; Alt+arrows move, with Shift for larger steps).

## Saving and loading

- [ ] Define a mind-map data model independent of JavaFX controls.
- [ ] Save and load maps in a documented format such as JSON.
- [ ] Add New, Open, and Save actions, including unsaved-change prompts.
- [ ] Handle malformed files, I/O errors, and unsupported file versions with helpful messages.
- [ ] Add automated tests for serialization and round-trip persistence.

## Structure and quality

- [ ] Separate model, view, and application behavior when the app grows beyond this example.
- [ ] Add unit tests for editing rules and node relationships.
- [ ] Add UI tests for key workflows if a JavaFX test setup is introduced.
- [ ] Test on supported operating systems and with different window sizes and display scaling.
- [ ] Document supported JDK/JavaFX versions and verify the Maven build in CI.
- [x] Add an accessibility baseline: keyboard navigation, accessible names/help, and focus indicators.
- [ ] Verify contrast and behavior with assistive technology across supported platforms.

## Deliberately out of scope for the bare-minimum version

- Collaboration and real-time synchronization.
- Rich-text editing, images, attachments, and arbitrary node shapes.
- Cloud storage, accounts, and import/export integrations.
- Automatic layout algorithms for very large maps.
