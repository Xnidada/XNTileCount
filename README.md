# XNTileCount

XNTileCount 用于统计已加载区块中的 TileEntity，并输出每个 TileEntity 的类型与精确 XYZ 坐标。

## 命令

```text
/xntc <世界名> [Tile范围] [x,y,z范围]
```

示例：

```text
/xntc world
/xntc world 100-500,800-1200
/xntc world 1-20 -100,50,-100~200,120,300
```

第二个参数按区块内匹配到的 TileEntity 数量筛选。第三个参数是包含边界的 XYZ 盒状范围，格式为 `x1,y1,z1~x2,y2,z2`。提供 XYZ 范围后，数量筛选也只针对范围内的 TileEntity。

命令需要 `XNTileCount.admin` 权限，默认只授予管理员。插件只扫描已经加载的区块。

## 本机构建

项目内的 `xntilecount-build` Skill 使用 `/opt/minecraft-tools/` 中的 Java 8 和 CatServer 前置离线编译：

```bash
bash .codex/skills/xntilecount-build/scripts/build.sh
```

产物位于 `build/XNTileCount.jar`，不会被提交到 Git。
