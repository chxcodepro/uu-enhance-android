#!/usr/bin/env python3
"""根据 AGP 的 output-metadata.json 生成 Release 说明（Markdown）。"""
import argparse
import json
import os

TEMPLATE = """## UU远程增强 {mod_name} ({mod_code})

目标应用：`com.netease.uuremote` {app_name}（versionCode {app_code}）。

本版新增传统 Xposed API 82 兼容模块，修复 LSPosed 1.9.2 加载现代入口时的
`ModuleMain.<init>` / `NoSuchMethodException` 错误；同时保留 libxposed API 102 模块。
传统模块检测到已内嵌本模块的 LSPatch 独立版时自动跳过，避免重复加载。

### 资产

- `io.github.miam1ku.uuunlocker-{mod_code}-{mod_name}.apk`
  **传统兼容模块**：适用于 LSPosed 1.9.2 等支持传统 Xposed API 82+ 的框架，作用域 `com.netease.uuremote`。
- `io.github.miam1ku.uuunlocker-{mod_code}-{mod_name}-modern.apk`
  **现代模块**：仅用于支持 libxposed API 102 的框架；不适用于 LSPosed 1.9.2。
- `uuyc-{app_name}-enhanced-{mod_name}.apk`
  **独立运行版**：用 LSPatch 把模块直接嵌进 UU远程 官方 APK，安装即用，
  不需要 root / LSPosed / LSPatch 管理器。
  使用现代模块；后续覆盖升级需要签名一致（本仓库使用固定自签名 key）。
- `SHA256SUMS.txt`：以上三个 APK 的 SHA-256 校验和。

### 解锁内容

画质（general / hd / bluray）、帧率（30 / 60 / 90 / 144）、自定义码率 200 Mbps、超级画质、
键鼠与手柄、多通道、中转连接、文件传输、国际通道、隐私增强、观影模式；
「我的」页显示 SVIP + 2099-12-31，并屏蔽会员到期推送。

**暂不可用**：创建房间时的**多主控**、**全球远控**。名额与节点权限都在服务端校验，
客户端没有可靠的本地判定点，目前没有找到合适的 PATCH 方案，因此不做假解锁。

### 安装

```bash
# 独立版（推荐，无需框架）
adb install -r uuyc-{app_name}-enhanced-{mod_name}.apk

# 模块版（LSPosed 1.9.2 等传统框架）
adb install -r io.github.miam1ku.uuunlocker-{mod_code}-{mod_name}.apk
```

模块安装后在 LSPosed 中启用，勾选 UU远程，并强行停止后重新打开目标应用。
两个模块 APK 包名和签名相同，选择符合框架的一个即可。

独立版与官方 UU远程 **包名相同、签名不同，不能共存或直接覆盖官方版**。
替换前请自行备份数据；已有本仓库独立版可覆盖升级。独立版已嵌入模块，不要同时对它启用外部模块。

源码提交：{source_sha}。

> ⚠️ **仅供学习与研究用途**：仅用于 Android 逆向与 Xposed 框架技术的个人学习与测试，
> 不得商用，也不得用于违反服务条款的场景；请于下载后 24 小时内删除，后果自负。
"""


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--metadata", required=True, help="AGP output-metadata.json")
    ap.add_argument("--out", required=True, help="输出 Markdown 路径")
    args = ap.parse_args()

    element = json.load(open(args.metadata, encoding="utf-8"))["elements"][0]
    text = TEMPLATE.format(
        mod_name=element["versionName"],
        mod_code=element["versionCode"],
        app_name=os.environ.get("APP_NAME", "unknown"),
        app_code=os.environ.get("APP_CODE", "unknown"),
        source_sha=os.environ.get("GITHUB_SHA", "local build"),
    )
    os.makedirs(os.path.dirname(os.path.abspath(args.out)), exist_ok=True)
    with open(args.out, "w", encoding="utf-8") as f:
        f.write(text)
    print(f"wrote {args.out}")


if __name__ == "__main__":
    main()
