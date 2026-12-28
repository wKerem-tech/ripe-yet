package io.github.wkeremtech.ripeyet.test;

import io.github.wkeremtech.ripeyet.RipeYet;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;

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
            world.getClientWorld().waitForChunksRender();
            context.runOnClient(mc -> {
                mc.options.menuBackgroundBlurriness().set(5);
                mc.options.framerateLimit().set(60);
            });
            BlockPos p = context.computeOnClient(mc -> mc.player.blockPosition());
            world.getServer().runCommand("gamerule random_tick_speed 0");
            world.getServer().runCommand("tp @p " + (p.getX() + 0.5) + " " + p.getY() + " " + (p.getZ() + 0.5) + " 0 48");
            String[][] cases = {
                {"wheat[age=3]", "42%"}, {"wheat[age=7]", "Ripe"}, {"beetroots[age=3]", "Ripe"}, {"carrots[age=0]", "0%"},
                {"sweet_berry_bush[age=3]", "Ripe"}, {"melon_stem[age=6]", "85%"}, {"beehive[honey_level=5]", "Honey 5 of 5"},
                {"composter[level=8]", "Ready"}, {"composter[level=2]", "2 of 7"}, {"water_cauldron[level=2]", "2 of 3"},
                {"cake[bites=3]", "4 slices left"}, {"cake[bites=2]", "5 slices left"}, {"respawn_anchor[charges=0]", "Empty"},
                {"redstone_wire[power=0,north=side,south=side,east=side,west=side]", "Power 0"}, {"stone", null},
            };
            String at = p.getX() + " " + p.getY() + " " + (p.getZ() + 1);
            String below = p.getX() + " " + (p.getY() - 1) + " " + (p.getZ() + 1);
            for (int i = 0; i < cases.length; i++) {
                String block = cases[i][0];
                boolean plant = block.matches("(wheat|beet|carr|melon).*");
                world.getServer().runCommand("setblock " + at + " air");
                world.getServer().runCommand("setblock " + below + (plant ? " farmland[moisture=7]" : " grass_block"));
                world.getServer().runCommand("setblock " + at + " " + block);
                context.waitTicks(6);
                String text = context.computeOnClient(mc -> RipeYet.current() == null ? null : RipeYet.current().text().getString());
                if (!java.util.Objects.equals(text, cases[i][1])) {
                    context.takeScreenshot("wrong");
                    throw new AssertionError("Failed: " + block + " shows " + text + " instead of " + cases[i][1]);
                }
                System.out.println("PLAYTEST ok: " + block + " shows " + text);
                if (i == 0 || i == 1 || i == 6 || i == 11) context.takeScreenshot("block-" + i);
            }
        }
    }
}
