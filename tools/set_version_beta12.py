"""Set version to v1.6.11-beta (Miuix 0.9.5-rc07 + 胶囊搜索框)."""
from pathlib import Path
import json

ROOT = Path(__file__).resolve().parent.parent
OLD_VER = "1.6.10-beta"
NEW_VER = "1.6.11-beta"
OLD_CODE = 175
NEW_CODE = 176
DATE = "2026-12-28"

CHANGELOG_HEAD = f"""# 更新内容

## v{NEW_VER}（{DATE}）

跟进 Miuix 0.9.5-rc07 并优化点开搜索时的输入框，可直接覆盖安装。
- 升级：Miuix 0.9.5-rc07（官方 Maven Central 暂未上架，采用上游 v0.9.5-rc07 标签本地构建的 Android 产物），升级即得弹窗退场释放底层触摸、底部弹层回弹关闭动画、统一平滑圆角与半透明填充偏色修复等
- 新增：点开搜索后显示 Miuix 风格胶囊搜索框（放大镜 + 输入时清除按钮），保持「点开才出现、在当前页就地过滤」的交互不变
- 修复：订阅规则 position 里显式写成 null 的可选坐标不再被当成字符串「null」，避免整条规则组失效
- 继承 v1.6.10-beta：液态玻璃底栏通透度调整
- 注意：这仍是 pre-release 测试版，正式通道是 v1.5.13；如 rc07 有界面回归请反馈，可覆盖回退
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
