# XNTileCount

XNTileCount 用于统计已加载区块中的 TileEntity，并支持按 XYZ 范围筛选和手持工具选区查询。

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

第二个参数按区块内匹配到的 TileEntity 数量筛选。第三个参数是包含边界的 XYZ 盒状范围，格式为 `x1,y1,z1~x2,y2,z2`，两个对角点的坐标顺序可以任意。提供 XYZ 范围后，数量筛选也只针对范围内的 TileEntity。

命令需要 `XNTileCount.admin` 权限，默认只授予管理员。插件只扫描已经加载的区块。

玩家也可以手持 `STONE_HOE` 选择范围。左键方块记录第一个点，右键方块记录第二个点，交互会被取消，不会破坏或使用方块。完成选区后直接输入 `/xntc`，插件会把选区内每个 TileEntity 的类型和 XYZ 坐标发送到玩家聊天框和服务器控制台。

## 本机构建

项目内的 `xntilecount-build` Skill 使用 `/opt/minecraft-tools/` 中的 Java 8 和 CatServer 前置离线编译：

```bash
bash .codex/skills/xntilecount-build/scripts/build.sh
```

产物位于 `build/XNTileCount.jar`，不会被提交到 Git。
