"""Set version to v1.6.2-beta (rc04 toolchain upgrade)."""
from pathlib import Path
import json

ROOT = Path(__file__).resolve().parent.parent
OLD_VER = "1.6.1-beta"
NEW_VER = "1.6.2-beta"
OLD_CODE = 166
NEW_CODE = 167
DATE = "2026-12-03"

CHANGELOG_HEAD = f"""# 更新内容

## v{NEW_VER}（{DATE}）

本版把 miuix 从 0.9.5-rc03 升到 rc04，并同步升级 Kotlin/KSP 工具链；界面与功能与 v1.6.1-beta 一致，可以直接覆盖安装。
- 变更：miuix 升级至 0.9.5-rc04；Kotlin 2.4.21→2.5.0、KSP 2.3.13→2.3.15
- 修复：上游 rc04 修正了背景模糊采样边界、玻璃 shader 与裁剪 backdrop 对齐、主题指示默认值，以及 OriginOS 系统应用的强制深色渲染
- 注意：这仍是 pre-release 测试版，正式通道是 v1.5.13；如有界面问题请反馈，可覆盖回退到正式版
"""

DESC = CHANGELOG_HEAD.split(f"## v{NEW_VER}（{DATE}）\n\n", 1)[1].rstrip() + "\n"

# 1. build.gradle.kts
p = ROOT / "gkd-app/build.gradle.kts"
s = p.read_text(encoding="utf-8")
if f'versionCode = {NEW_CODE}' in s and f'versionName = "{NEW_VER}"' in s:
    print("build.gradle.kts already at new version, skipping")
else:
    assert f'versionCode = {OLD_CODE}' in s and f'versionName = "{OLD_VER}"' in s
    s = s.replace(f'versionCode = {OLD_CODE}', f'versionCode = {NEW_CODE}', 1)
    s = s.replace(f'versionName = "{OLD_VER}"', f'versionName = "{NEW_VER}"', 1)
    p.write_text(s, encoding="utf-8")

# 2. CHANGELOG.md
p = ROOT / "CHANGELOG.md"
s = p.read_text(encoding="utf-8")
lines = s.splitlines()
# replace everything from line 0 up to (not including) the second '## ' section
idx = next(i for i, line in enumerate(lines) if i > 0 and line.startswith("## "))
rest = "\n".join(lines[idx:])
p.write_text(CHANGELOG_HEAD + "\n" + rest, encoding="utf-8")

# 3. version/beta.json
p = ROOT / "version/beta.json"
d = json.loads(p.read_text(encoding="utf-8"))
d["versionCode"] = NEW_CODE
d["versionName"] = NEW_VER
d["changelog"] = f"v{NEW_VER}\n\n{DESC}"
d["downloadUrl"] = f"https://github.com/10268697/GKD-XAP/releases/download/v{NEW_VER}/GKD-XAP-v{NEW_VER}.apk"
d["fileSize"] = 0
d["sha256"] = None
d["versionLogs"] = [{"name": NEW_VER, "code": NEW_CODE, "desc": DESC}] + [
    v for v in d["versionLogs"] if v["name"] != NEW_VER
]
p.write_text(json.dumps(d, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

# 4. version/stable.json 同步更新（release_metadata.validate 要求两个 channel 都与当前版本一致）
p = ROOT / "version/stable.json"
d = json.loads(p.read_text(encoding="utf-8"))
d["versionCode"] = NEW_CODE
d["versionName"] = NEW_VER
d["changelog"] = f"v{NEW_VER}\n\n{DESC}"
d["downloadUrl"] = f"https://github.com/10268697/GKD-XAP/releases/download/v{NEW_VER}/GKD-XAP-v{NEW_VER}.apk"
d["fileSize"] = 0
d["sha256"] = None
d["versionLogs"] = [{"name": NEW_VER, "code": NEW_CODE, "desc": DESC}] + [
    v for v in d["versionLogs"] if v["name"] != NEW_VER
]
p.write_text(json.dumps(d, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

print(f"Done: {OLD_VER}({OLD_CODE}) -> {NEW_VER}({NEW_CODE})")
