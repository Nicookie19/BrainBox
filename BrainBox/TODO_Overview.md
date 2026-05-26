BrainBox — Overview & TODO

Summary
- BrainBox is an offline Java Swing quizzing application focused on Java fundamentals and small programming quizzes.
- Data persistence: JSON stored under `BrainBoxData/brainbox_data.json`.
- Roles: Brainmaster (admin), Braineer (user), Guest (limited access).

Key Features (requirements mapping)
- Add: Create quizzes (`CreateQuizFrame`), add users (`AccountManagementFrame`).
- Edit: Edit user password/role (Account Management edit flow implemented).
- Delete: Delete users (brainmaster protected), delete unused data via DB methods.
- View: Review quizzes and leaderboard (`ReviewQuizFrame`).
- Search: User search in Account Management; quiz search in `TakeQuizFrame`.

Main JFrames (forms)
- `SplashFrame` — startup splash/progress
- `LoginFrame` — login / guest entry
- `MainMenuFrame` — navigation hub
- `CreateQuizFrame` — quiz creation UI
- `TakeQuizFrame` — quiz-taking UI
- `ReviewQuizFrame` — review + leaderboard
- `AccountManagementFrame` — manage users (Brainmaster only)
- `SettingsFrame` — app preferences

Data & Defaults
- Data file: `BrainBoxData/brainbox_data.json` (auto-created)
- Default accounts (from data file):
  - Brainmaster: username `brainmaster` / password `admin123`
  - Braineer: username `student` / password `student123`
  - Guest: no credentials (limited)

Files of interest
- `src/brainbox/Database.java` — load/save logic, seed data, getters
- `src/brainbox/JsonData.java` — small JSON parser/serializer
- UI frames: `src/brainbox/*.java` (see project `src/brainbox/`)

Recent changes (work done)
- Added user search and edit/save/cancel in `AccountManagementFrame`.
- Added quiz search/filter in `TakeQuizFrame`.
- Verified JSON persistence and seeded sample quiz and users.

Immediate TODOs (high priority)
1. Run & smoke-test the app locally (compile + UI flows). (owner: you / can run locally)
2. Test Account flows: add, edit, delete, search; ensure JSON updates reflect changes.
3. Test Quiz flows: create quiz, search, take quiz, timer expiration, results saved.
4. Verify protected rules: cannot delete Brainmaster, cannot delete current logged-in user.
5. Confirm `BrainBoxData/brainbox_data.json` permissions and correctness after operations.

Planned enhancements (medium priority)
- Add "Remember Me" login persistence and secure storage option.
- Import/export question banks (JSON import/export UI).
- Add multimedia support for questions (images/audio).
- Improve UI aesthetics + accessibility (keyboard nav, labels, focus order).
- Add unit/integration tests for `Database` and JSON parsing.
- Add logging and better error dialogs (user-friendly messages).

Nice-to-have (low priority)
- Adaptive quiz difficulty algorithm.
- Cloud sync / backup support (opt-in).
- Reporting and analytics for Brainmaster.

How you can proceed
- I can compile & run the app and report test results, or I can open specific files and implement any enhancements you pick from the TODO lists. Tell me which next step you want me to take.

--
Generated on: 2026-05-26
