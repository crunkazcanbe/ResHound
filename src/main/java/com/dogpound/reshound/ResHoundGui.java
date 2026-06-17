package com.dogpound.reshound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWVidMode;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Adds the "Resolution" cycle button to GuiVideoSettings and applies the chosen
 * monitor resolution via GLFW (LWJGL3, as used by Cleanroom).
 */
public class ResHoundGui {

    private static final int BTN_ID = 0x52487E; // "RHr" — unlikely to clash with vanilla ids

    /** {width, height} of each distinct monitor resolution, largest first. */
    private List<int[]> modes;
    private int index = -1;
    private GuiButton button;

    // Common windowed-friendly resolutions (16:9 + 16:10 + 4:3), incl. Steam Deck's 800p.
    private static final int[][] COMMON = {
        {3840, 2160}, {2560, 1600}, {2560, 1440}, {1920, 1200}, {1920, 1080},
        {1680, 1050}, {1600, 900}, {1440, 900}, {1366, 768}, {1280, 800},
        {1280, 720}, {1024, 768}, {960, 600}, {854, 480}, {800, 600}
    };

    // ---- resolution enumeration ----
    // In windowed mode the game can be ANY size, so we offer a curated list of common
    // resolutions merged with whatever the monitor reports, capped to the panel size.
    private void ensureModes() {
        if (modes != null) return;
        List<int[]> out = new ArrayList<int[]>();
        Set<Long> seen = new LinkedHashSet<Long>();
        int maxW = Integer.MAX_VALUE, maxH = Integer.MAX_VALUE;
        List<int[]> candidates = new ArrayList<int[]>();
        try {
            long monitor = GLFW.glfwGetPrimaryMonitor();
            if (monitor != 0L) {
                GLFWVidMode cur = GLFW.glfwGetVideoMode(monitor);   // native desktop mode
                if (cur != null) { maxW = cur.width(); maxH = cur.height(); }
                GLFWVidMode.Buffer buf = GLFW.glfwGetVideoModes(monitor);
                if (buf != null) {
                    for (int i = 0; i < buf.limit(); i++) {
                        GLFWVidMode m = buf.get(i);
                        candidates.add(new int[]{m.width(), m.height()});
                    }
                }
            }
        } catch (Throwable t) {
            // GLFW unavailable (dev/headless) — fall back to the common list below
        }
        for (int[] m : COMMON) candidates.add(m);
        // make sure the native panel resolution is offered
        if (maxW != Integer.MAX_VALUE) candidates.add(new int[]{maxW, maxH});

        for (int[] m : candidates) {
            int w = m[0], h = m[1];
            if (w < 800 || h < 600) continue;          // skip tiny modes
            if (w > maxW || h > maxH) continue;         // don't exceed the panel
            long key = (((long) w) << 32) | (h & 0xffffffffL);
            if (seen.add(key)) out.add(new int[]{w, h});
        }
        // largest area first
        out.sort(new java.util.Comparator<int[]>() {
            public int compare(int[] a, int[] b) { return (b[0] * b[1]) - (a[0] * a[1]); }
        });
        modes = out;
    }

    private int detectCurrentIndex() {
        Minecraft mc = Minecraft.getMinecraft();
        for (int i = 0; i < modes.size(); i++) {
            if (modes.get(i)[0] == mc.displayWidth && modes.get(i)[1] == mc.displayHeight) return i;
        }
        return 0;
    }

    private String label() {
        if (modes == null || modes.isEmpty()) return "Resolution: N/A";
        int i = Math.max(0, Math.min(index, modes.size() - 1));
        int[] m = modes.get(i);
        return "Resolution: " + m[0] + " x " + m[1];
    }

    private void apply(int i) {
        if (modes == null || modes.isEmpty()) return;
        int[] m = modes.get(i);
        try {
            long window = GLFW.glfwGetCurrentContext();
            if (window != 0L) GLFW.glfwSetWindowSize(window, m[0], m[1]);
        } catch (Throwable ignored) { }
        // tell Minecraft to rebuild its framebuffer + GUI scale at the new size
        try { Minecraft.getMinecraft().resize(m[0], m[1]); } catch (Throwable ignored) { }
    }

    // ---- add the button to Video Settings ----
    @SubscribeEvent
    public void onInit(GuiScreenEvent.InitGuiEvent.Post e) {
        if (!(e.getGui() instanceof GuiVideoSettings)) return;
        ensureModes();
        if (modes.isEmpty()) return;
        if (index < 0) index = detectCurrentIndex();

        GuiScreen gui = e.getGui();
        List<GuiButton> list = e.getButtonList();

        // find the grid of option buttons (vanilla uses width 150) and the Done button
        int maxY = Integer.MIN_VALUE;
        int countAtMaxY = 0;
        GuiButton done = null;
        for (GuiButton b : list) {
            if (b.id == 200) done = b;          // Done
            if (b.width == 150) maxY = Math.max(maxY, b.y);
        }
        for (GuiButton b : list) if (b.width == 150 && b.y == maxY) countAtMaxY++;

        int bx, by;
        if (maxY == Integer.MIN_VALUE) {                 // no grid found — top-left fallback
            bx = gui.width / 2 - 155; by = gui.height / 6 - 12;
        } else if (countAtMaxY == 1) {                   // empty right slot in the last row
            bx = gui.width / 2 + 5;  by = maxY;
        } else {                                         // start a new row, nudge Done down
            bx = gui.width / 2 - 155; by = maxY + 24;
            if (done != null && by + 20 >= done.y) done.y += 24;
        }

        button = new GuiButton(BTN_ID, bx, by, 150, 20, label());
        list.add(button);
    }

    // ---- handle clicks ----
    @SubscribeEvent
    public void onAction(GuiScreenEvent.ActionPerformedEvent.Pre e) {
        if (button == null || e.getButton() != button) return;
        if (modes == null || modes.isEmpty()) return;
        index = (index + 1) % modes.size();
        apply(index);
        button.displayString = label();
    }
}
