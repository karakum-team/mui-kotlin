# Check reproducibility of generated output

Use [tree_snapshot.py](../scripts/tree_snapshot.py) with Python 3.9+ on a regenerable directory
of regular files. From the repository root, set `OUTPUT` to the generated directory and
`MANIFEST` to a fresh temporary file path outside the repository.

1. Inspect the diff, wait for formatting and stop concurrent writes. Save the candidate before
   the clean build.
2. Run the project's clean build at the same revision in the same environment. Stop on failure.
   Leftover files cannot prove that generation succeeded.
3. Compare the fresh output with the saved snapshot. If the candidate changes, use a new manifest
   and repeat the process.

```sh
SNAPSHOT_TOOL=.agents/skills/parallel-worktrees/scripts/tree_snapshot.py
python3 "$SNAPSHOT_TOOL" save "$OUTPUT" "$MANIFEST"
# Run the clean build here and confirm success before comparing.
python3 "$SNAPSHOT_TOOL" check "$OUTPUT" "$MANIFEST"
```

Exit code 0 means success. Code 1 lists added, removed or changed paths. Code 2 indicates an
input or I/O error. The manifest records relative paths and SHA-256 content hashes, including
untracked files. Permissions, timestamps and empty directories are ignored. The script rejects
symlinks within the tree, leaves existing snapshots intact and never edits generated files.
Review declaration correctness separately.
