"""Set version to v1.6.5-beta (thorough fix for residual keyboard on detail page)."""
from pathlib import Path
import json

ROOT = Path(__file__).resolve().parent.parent
OLD_VER = "1.6.4-beta"
NEW_VER = "1.6.5-beta"
OLD_CODE = 169
NEW_CODE = 170
DATE = "2026-12-03"

CHANGELOG_HEAD = f"""# 更新内容

## v{NEW_VER}（{DATE}）

这是 v1.6.4-beta 的修复版，只修输入法残留这一个问题，其它与 v1.6.4-beta 一致，可以直接覆盖安装。
- 修复：从应用列表搜索结果点进应用详情页后输入法仍然弹出。根因是导航转场时应用列表页被重建，重建的搜索框把新页面误当成自己的归属，延迟 300ms 的自动聚焦又把键盘抢回详情页。现在导航后短时间内不再自动聚焦，且点应用进详情前会先关掉搜索框，从源头移除会被重建的聚焦字段
- 继承 v1.6.4-beta 的两项修复：搜索框延迟自动聚焦的路由守卫、API Key 显示/隐藏按钮的闭眼/睁眼图标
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

# 2. CHANGELOG.md — replace first section, keep the rest, drop duplicate version blocks
p = ROOT / "CHANGELOG.md"
lines = p.read_text(encoding="utf-8").splitlines()
idx = next(i for i, line in enumerate(lines) if i > 0 and line.startswith("## "))
rest = lines[idx:]
seen = set()
deduped = []
skipping = False
for line in rest:
    if line.startswith("## "):
        name = line.split("（", 1)[0]
        skipping = name in seen
        if not skipping:
            seen.add(name)
    if not skipping:
        deduped.append(line)
p.write_text(CHANGELOG_HEAD + "\n" + "\n".join(deduped) + "\n", encoding="utf-8")

# 3/4. version json channels
for channel in ("beta", "stable"):
    p = ROOT / f"version/{channel}.json"
    d = json.loads(p.read_text(encoding="utf-8"))
    d["versionCode"] = NEW_CODE
    d["versionName"] = NEW_VER
    d["changelog"] = f"v{NEW_VER}\n\n{DESC}"
    d["downloadUrl"] = f"https://github.com/10268697/GKD-XAP/releases/download/v{NEW_VER}/GKD-XAP-v{NEW_VER}.apk"
    d["fileSize"] = 0
    d["sha256"] = None
    logs = [{"name": NEW_VER, "code": NEW_CODE, "desc": DESC}]
    seen = set()
    for v in d["versionLogs"]:
        if v["name"] == NEW_VER or v["name"] in seen:
            continue
        seen.add(v["name"])
        logs.append(v)
    d["versionLogs"] = logs
    p.write_text(json.dumps(d, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

print(f"Done: {OLD_VER}({OLD_CODE}) -> {NEW_VER}({NEW_CODE})")
