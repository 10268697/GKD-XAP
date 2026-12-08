"""Set version to v1.6.7-beta (splash 品牌 logo + 依赖优化)."""
from pathlib import Path
import json

ROOT = Path(__file__).resolve().parent.parent
OLD_VER = "1.6.6-beta"
NEW_VER = "1.6.7-beta"
OLD_CODE = 171
NEW_CODE = 172
DATE = "2026-12-09"

CHANGELOG_HEAD = f"""# 更新内容

## v{NEW_VER}（{DATE}）

更新开屏品牌 logo，并做了一轮依赖精简与升级，可直接覆盖安装。
- 开屏：品牌纹样（三人形 + 菱形）替代原来的 GKD 字母，下方带 GKD-XAP 字样，深浅主题分别适配黑白配色，与桌面图标视觉统一
- 关于：分享弹窗移除 Google Play 链接，只保留分享 APK 与保存到下载
- 优化：删除零引用的 material-icons-extended（debug 包体积减少约 7.45 MB，正式包因 R8 已剥离未用图标，体积不变）
- 升级：Compose 1.13.1、AGP 9.5.3、Coil 3.7.0、Ktor 3.6.2、Lifecycle 2.11.1、serialization 1.13.0 等依赖补丁版本
- 继承 v1.6.6-beta：miuix 0.9.5-rc05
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
