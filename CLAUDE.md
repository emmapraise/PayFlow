# Task workflow

Every change belongs to an issue on the PayFlow board (GitHub project 2), assigned to emmapraise.

1. `scripts/task.sh start <issue>` before touching code: branches from `main` and moves the issue to In Progress.
2. Commit the work.
3. `scripts/task.sh done`: pushes and opens a PR into `main` with `Closes #<issue>`.

The CI workflow already on `main` (`.github/workflows/ci.yml`) approves and merges the PR when tests and review pass, which closes the issue and moves it to Done.
PRs that change `.github/workflows/` are merged by hand.

New issues: `gh issue create --assignee @me`, then add them to the board.
Do not credit Claude in commits or PR descriptions.
