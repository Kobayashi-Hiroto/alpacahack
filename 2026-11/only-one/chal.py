import subprocess

import os
from pathlib import Path

def list_commands() -> list[str]:
    exts = {e.lower() for e in os.environ.get("PATHEXT", "").split(";") if e}
    found: set[str] = set()

    for directory in os.environ.get("PATH", "").split(os.pathsep):
        if not directory:
            continue
        p = Path(directory)
        if not p.is_dir():
            continue
        try:
            for entry in p.iterdir():
                if not entry.is_file():
                    continue
                if os.name == "nt":
                    if entry.suffix.lower() in exts:
                        found.add(entry.name)
                else:
                    if os.access(entry, os.X_OK):
                        found.add(entry.name)
                if len(entry.name) == 1:
                    print(f"Found single-character command: {entry.name}")
        except PermissionError:
            continue

    return sorted(found)

cmds = list_commands()
print(f"{len(cmds)} 件:", cmds)

command = input("$ ")[:1]
subprocess.run([command]).check_returncode()
print("FLAG: Alpaca{REDACTED}")
