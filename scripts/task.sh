#!/usr/bin/env bash
# scripts/task.sh start <issue>   branch from main, assign to you, move to In Progress
# scripts/task.sh done            push and open a PR that closes the issue
# Needs: gh auth refresh -s project
set -euo pipefail

OWNER=emmapraise
BOARD=2

case ${1:-} in
  start)
    n=${2:?issue number}
    git diff --quiet HEAD || { echo "Commit or stash your changes first."; exit 1; }
    slug=$(gh issue view "$n" --json title --jq '.title|ascii_downcase|gsub("[^a-z0-9]+";"-")|.[0:40]|sub("-$";"")')
    branch="$n-${slug:-task}"
    git switch -q main
    git pull -q --ff-only
    if git show-ref -q "refs/heads/$branch"; then
      git switch -q "$branch"
    elif git ls-remote --exit-code --heads origin "$branch" >/dev/null; then
      git fetch -q origin "$branch"
      git switch -q --track "origin/$branch"
    else
      gh issue develop "$n" --base main --name "$branch" --checkout
    fi
    url=$(gh issue edit "$n" --add-assignee @me)
    item=$(gh project item-add $BOARD --owner $OWNER --url "$url" --format json --jq .id)
    project=$(gh project view $BOARD --owner $OWNER --format json --jq .id)
    read -r field option <<<"$(gh project field-list $BOARD --owner $OWNER --format json \
      --jq '.fields[]|select(.name=="Status")|"\(.id) \(.options[]|select(.name=="In Progress").id)"')" || true
    [[ -n ${field:-} && -n ${option:-} ]] || { echo "Board $BOARD has no 'In Progress' status."; exit 1; }
    gh project item-edit --project-id "$project" --id "$item" --field-id "$field" --single-select-option-id "$option" >/dev/null
    echo "Issue #$n is In Progress on branch $branch"
    ;;
  done)
    branch=$(git branch --show-current)
    n=${branch%%-*}
    [[ $n =~ ^[0-9]+$ ]] || { echo "Branch '$branch' does not start with an issue number."; exit 1; }
    git diff --quiet HEAD || { echo "Commit your changes first."; exit 1; }
    git push -u origin HEAD
    gh pr create --base main --title "$(gh issue view "$n" --json title --jq .title)" --body "Closes #$n" --assignee @me
    ;;
  *)
    echo "usage: $0 start <issue> | done"
    exit 1
    ;;
esac
