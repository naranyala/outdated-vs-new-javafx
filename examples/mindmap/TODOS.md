# Mind Map App TODOs

This list tracks possible improvements to the minimal JavaFX mind-map example. Keep the app small and prioritize features that make the core create-and-arrange workflow more useful.

## Core editing

- [x] Add a way to delete the selected node, including a clear policy for its descendants (deleting a node also deletes its descendants; the root is protected).
- [ ] Support undo and redo for adding, moving, renaming, and deleting nodes.
- [ ] Add keyboard shortcuts for common actions (child, sibling, rename, and delete are implemented; undo and redo remain).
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
- [ ] Review accessibility: keyboard navigation, accessible names, focus indicators, and contrast.

## Deliberately out of scope for the bare-minimum version

- Collaboration and real-time synchronization.
- Rich-text editing, images, attachments, and arbitrary node shapes.
- Cloud storage, accounts, and import/export integrations.
- Automatic layout algorithms for very large maps.
