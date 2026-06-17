# 🐾 ResHound

A tiny client-side **Minecraft 1.12.2** mod that adds a **Resolution** button to the
**Video Settings** screen. Click it to cycle through *every resolution your monitor
supports* — auto-detected — and it applies instantly by resizing the game window.

Built for the **Cleanroom** loader (LWJGL3), where it talks to **GLFW** directly.

## Why?

Vanilla 1.12.2 has no in-game resolution picker — in windowed mode you just drag the
window, and fullscreen forces your desktop resolution (and on some setups fullscreen
is buggy, putting half the window off-screen). ResHound fixes that: pick any supported
resolution from a button, **in windowed mode**, no fullscreen required.

## Features

- **Auto-detects** your monitor's resolutions via `glfwGetVideoModes` — no config, no list to maintain.
- One **"Resolution: W x H"** button right in *Options → Video Settings*.
- Each click cycles to the next resolution (largest → smallest, then loops) and **applies it live**.
- **Windowed-friendly** — resizes the window with `glfwSetWindowSize`; no fullscreen toggle needed.
- Client-side only, ~6 KB, no dependencies beyond what Cleanroom already provides.

## Install

1. Use Minecraft **1.12.2** on the **Cleanroom** loader (LWJGL3).
2. Drop `ResHound-1.12.2-1.0.0.jar` into your instance's `mods/` folder.
3. Launch → **Options → Video Settings** → click the **Resolution** button to cycle.

## How it works

ResHound hooks Forge's `GuiScreenEvent` to inject a button into `GuiVideoSettings`.
On click it walks the list of monitor video modes from GLFW, picks the next one, calls
`glfwSetWindowSize(...)`, then `Minecraft.resize(...)` so the framebuffer and GUI scale
rebuild at the new size.

## Build from source

Requires JDK 8 (ForgeGradle 3). The GLFW calls are compiled against LWJGL3
(`compileOnly`) and provided at runtime by Cleanroom.

```bash
JAVA_HOME=/path/to/jdk8 ./gradlew build
# -> build/libs/ResHound-1.12.2-1.0.0.jar
```

## License

MIT — see [LICENSE](LICENSE).

---

Made for the **DogPound** modpack. 🐶
