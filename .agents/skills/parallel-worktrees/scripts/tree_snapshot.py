"""Compare reproducible file output with an earlier candidate, independently of Git."""

import argparse
import hashlib
import json
import sys
from pathlib import Path


def scan(root):
    if not root.is_dir():
        raise ValueError(f"Missing output directory: {root}")
    files = {}

    def visit(directory):
        for path in sorted(directory.iterdir()):
            if path.is_symlink():
                raise ValueError(f"Symlink in generated output: {path}")
            if path.is_dir():
                visit(path)
            elif path.is_file():
                digest = hashlib.sha256()
                with path.open("rb") as stream:
                    for chunk in iter(lambda: stream.read(1024 * 1024), b""):
                        digest.update(chunk)
                files[path.relative_to(root).as_posix()] = digest.hexdigest()
            else:
                raise ValueError(f"Unsupported file: {path}")

    visit(root)
    return files


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("mode", choices=("save", "check"))
    parser.add_argument("root", type=Path)
    parser.add_argument("manifest", type=Path)
    args = parser.parse_args()
    root = args.root.resolve()
    manifest = args.manifest.resolve()
    if root == manifest or root in manifest.parents or args.manifest.is_symlink():
        parser.error("Use a regular manifest outside the output directory")
    files = scan(root)
    data = json.dumps(files, sort_keys=True, separators=(",", ":")).encode()
    if args.mode == "save":
        if not files:
            parser.error("Refusing to save an empty candidate")
        with manifest.open("xb") as stream:
            stream.write(data)
    else:
        previous = json.loads(manifest.read_bytes())
        if not isinstance(previous, dict) or not previous:
            parser.error("Expected a nonempty file manifest")
        if previous != files:
            for name in sorted(previous.keys() | files.keys()):
                if name not in previous:
                    print("added", name)
                elif name not in files:
                    print("removed", name)
                elif files[name] != previous[name]:
                    print("changed", name)
            return 1
    print(f"{args.mode}: {len(files)} files, SHA-256 {hashlib.sha256(data).hexdigest()}")
    return 0


if __name__ == "__main__":
    try:
        sys.exit(main())
    except (OSError, ValueError, RuntimeError) as exc:
        print(exc, file=sys.stderr)
        sys.exit(2)
