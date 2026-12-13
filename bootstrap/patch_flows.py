#!/usr/bin/env python3
"""Keep the upstream Maestro smoke flows aligned with the fork's app identity."""
from pathlib import Path
import re
import sys

root = Path(sys.argv[1] if len(sys.argv) > 1 else ".").resolve()
flow_root = root / "flows"
if not flow_root.is_dir():
    raise SystemExit("Missing flows/ directory; import the launcher source first.")

changed = []
for path in flow_root.rglob("*.yaml"):
    before = path.read_text(encoding="utf-8")
    after = re.sub(
        r"(?m)^appId:\s*dev\.vulcanlauncher\s*$",
        "appId: app.avolu.spatiallauncher",
        before,
    )
    after = re.sub(
        r'((?:tapOn|longPressOn|assertVisible|assertNotVisible|text|above|below|element|leftOf|rightOf)\s*:)\s*"Vulcan"',
        r'\1 "Spatial Launcher"',
        after,
    )
    if after != before:
        path.write_text(after, encoding="utf-8")
        changed.append(path.relative_to(root).as_posix())

print("Updated flow files: " + (", ".join(changed) if changed else "none; already current"))
