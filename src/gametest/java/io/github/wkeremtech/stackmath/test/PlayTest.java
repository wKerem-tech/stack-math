package io.github.wkeremtech.stackmath.test;

import io.github.wkeremtech.stackmath.StackMath;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.ChatScreen;

public final class PlayTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        // The test machine has no graphics card: draw little until the world is there, or nothing is left to make it.
        context.runOnClient(mc -> {
            mc.options.menuBackgroundBlurriness().set(0);
            mc.options.framerateLimit().set(10);
            mc.options.renderDistance().set(5);
            mc.options.simulationDistance().set(5);
        });
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            context.runOnClient(mc -> {
                mc.options.menuBackgroundBlurriness().set(5);
                mc.options.framerateLimit().set(60);
            });
            world.getClientWorld().waitForChunksRender();
            var server = world.getServer();
            String[][] sums = {{"calc 12*64+5", "773"}, {"calc 3s+12", "204"}, {"calc ans*100", "20400"}, {"calc 200 of 16", "200"}};
            for (String[] sum : sums) {
                type(context, "/" + sum[0]);
                check(context.computeOnClient(mc -> StackMath.last()) == Double.parseDouble(sum[1]), sum[0] + " is " + sum[1]);
            }
            type(context, "/calc 5/0");
            context.takeScreenshot("chat");
        }
    }

    private static void type(ClientGameTestContext context, String text) {
        context.setScreen(() -> new ChatScreen("", false));
        context.waitTicks(2);
        context.getInput().typeChars(text);
        context.waitTicks(2);
        context.getInput().pressKey(org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER);
        context.waitTicks(4);
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError("Failed: " + what);
        System.out.println("PLAYTEST ok: " + what);
    }
}
