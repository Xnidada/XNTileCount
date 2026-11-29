---
name: xntilecount-build
description: Build the XNTileCount Bukkit plugin offline with the Java 8 and CatServer tools installed under /opt/minecraft-tools.
---

# XNTileCount build

Use this project-local skill when the XNTileCount JAR needs to be rebuilt. Run the bundled script from the repository root:

```bash
bash .codex/skills/xntilecount-build/scripts/build.sh
```

The script uses `/opt/minecraft-tools/jdk8/bin` and `/opt/minecraft-tools/plugin_use/CatServer-9327a3a-universal.jar` directly, so the build does not download dependencies. It compiles UTF-8 Java 8 classes, copies `src/main/resources`, creates `build/XNTileCount.jar`, and validates `plugin.yml`, the main class, and Java class-file version 52.

Do not add the generated `build/` directory or any JAR to Git. The server must still be used for runtime loading verification because this skill only performs offline compilation and archive checks.
