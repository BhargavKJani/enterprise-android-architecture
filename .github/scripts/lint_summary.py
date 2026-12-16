"""Print Android Lint errors from every module's XML report as plain text.

Used by CI to put the failures into the job summary, so they are readable
without downloading artifacts or opening the raw log.
"""

import pathlib
import sys
import xml.etree.ElementTree as ET

root = pathlib.Path(sys.argv[1] if len(sys.argv) > 1 else ".")
reports = sorted(root.glob("**/build/reports/lint-results-debug.xml"))
if not reports:
    print("No lint XML reports found (the build may have failed before lint ran).")

for report in reports:
    issues = ET.parse(report).getroot().findall("issue")
    errors = [i for i in issues if i.get("severity") in ("Error", "Fatal")]
    module = report.relative_to(root).parts[:-4]
    print(f"== {'/'.join(module) or '.'}: {len(errors)} error(s), {len(issues) - len(errors)} other issue(s)")
    for issue in errors:
        location = issue.find("location")
        where = ""
        if location is not None:
            file = pathlib.Path(location.get("file", "?"))
            try:
                file = file.relative_to(root.resolve())
            except ValueError:
                pass
            where = f"{file}:{location.get('line', '?')}"
        print(f"  [{issue.get('severity')}] {issue.get('id')}: {issue.get('message')}")
        print(f"      at {where}")
