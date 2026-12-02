#!/usr/bin/env python3
"""一次性脚本：切到 v1.6.1-beta（versionCode 166），修顶栏按钮滚动后变大的问题。"""
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
CODE = 166
NAME = "1.6.1-beta"
TAG = "v" + NAME
DATE = "2026-12-02"

NOTES = (
    "这是 v1.6.0-beta 的修复版，只修一个界面问题，其它与 v1.6.0-beta 一致，"
    "可以直接覆盖安装。\n"
    "- 修复：应用列表等页面向下滚动后，顶栏的排序、白名单按钮会出现明显偏大的玻璃底色块，"
    "看起来像按钮突然变大。现在顶栏图标按钮统一为透明底，与搜索按钮一致，滚动时不再有底色块\n"
    "- 注意：这仍是 pre-release 测试版，正式通道是 v1.5.13；"
    "如有其它图标或界面问题请反馈，可覆盖回退到正式版\n"
)
CHANGELOG_ENTRY = f"## {TAG}（{DATE}）\n\n{NOTES}\n> 正式 APK 由 {TAG} 标签触发的 GitHub Actions 使用仓库签名配置构建和发布。\n\n"

# 1) build.gradle.kts
p = ROOT / "gkd-app/build.gradle.kts"
s = p.read_text(encoding="utf-8")
s = re.sub(r"versionCode\s*=\s*\d+", f"versionCode = {CODE}", s, count=1)
s = re.sub(r'versionName\s*=\s*"[^"]+"', f'versionName = "{NAME}"', s, count=1)
p.write_text(s, encoding="utf-8")
print("build.gradle.kts OK")

# 2) CHANGELOG.md: prepend new section after the title
p = ROOT / "CHANGELOG.md"
s = p.read_text(encoding="utf-8")
lines = s.splitlines(keepends=True)
title_end = 1
for i, line in enumerate(lines):
    if line.startswith("# "):
        title_end = i + 1
        break
insert_at = title_end
if insert_at < len(lines) and not lines[insert_at].strip():
    insert_at += 1
lines.insert(insert_at, CHANGELOG_ENTRY)
p.write_text("".join(lines), encoding="utf-8")
print("CHANGELOG.md OK")

# 3) version json (both channels)
expected_url = f"https://github.com/10268697/GKD-XAP/releases/download/{TAG}/GKD-XAP-{TAG}.apk"
for channel in ("stable", "beta"):
    p = ROOT / f"version/{channel}.json"
    d = json.loads(p.read_text(encoding="utf-8"))
    d["versionCode"] = CODE
    d["versionName"] = NAME
    d["changelog"] = TAG + "\n\n" + NOTES
    d["downloadUrl"] = expected_url
    d["fileSize"] = 0
    d["sha256"] = None
    d["versionLogs"] = [x for x in d["versionLogs"] if x.get("name") != NAME]
    d["versionLogs"].insert(0, {"name": NAME, "code": CODE, "desc": NOTES})
    p.write_text(json.dumps(d, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"version/{channel}.json OK")
