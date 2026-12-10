package com.chronodawn.forge.gametest;

import com.chronodawn.ChronoDawn;
import com.chronodawn.gametest.ChronoDawnGameTestLogic;
import com.chronodawn.gametest.RegistryDrivenTestGenerator;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.world.level.block.Rotation;
import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

/**
 * GameTests for Chrono Dawn on Forge 1.20.1.
 *
 * Mirrors the NeoForge registration: registry-driven tests plus the player input tests are
 * produced by one {@link GameTestGenerator}. The event only fires when the dev server is
 * started with the gameTestServer run configuration, so normal runs never load these tests.
 */
@Mod.EventBusSubscriber(modid = ChronoDawn.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ChronoDawnGameTestsForge {

    private static final String BATCH = "chronodawn";
    // Empty 10x10x10 template, converted from the shared 1.21.1 one by common-1.20.1's convertNbt.
    private static final String TEMPLATE = "chronodawn:empty_test";
    private static final int DEFAULT_TIMEOUT = 100;

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        event.register(ChronoDawnGameTestsForge.class);
        ChronoDawn.LOGGER.debug("Registered ChronoDawn GameTests for Forge");
    }

    @GameTestGenerator
    public static Collection<TestFunction> generateTests() {
        List<TestFunction> tests = new ArrayList<>();

        for (var namedTest : RegistryDrivenTestGenerator.generateAllTests()) {
            tests.add(new TestFunction(
                BATCH,
                namedTest.name(),
                TEMPLATE,
                Rotation.NONE,
                namedTest.timeoutTicks(),
                0L,
                true,
                namedTest.test()
            ));
        }

        tests.add(createTest("testMockPlayerCanBeCreated",
            ChronoDawnGameTestLogic.TEST_MOCK_PLAYER_CAN_BE_CREATED));
        tests.add(createTest("testPlayerCanEquipChestplate",
            ChronoDawnGameTestLogic.TEST_PLAYER_CAN_EQUIP_CHESTPLATE));
        tests.add(createTest("testTimeTyrantMailCanBeEquipped",
            ChronoDawnGameTestLogic.TEST_TIME_TYRANT_MAIL_CAN_BE_EQUIPPED));
        tests.add(createTest("testPlayerCanHoldChronoblade",
            ChronoDawnGameTestLogic.TEST_PLAYER_CAN_HOLD_CHRONOBLADE));
        tests.add(createTest("testPlayerCanEquipFullArmorSet",
            ChronoDawnGameTestLogic.TEST_PLAYER_CAN_EQUIP_FULL_ARMOR_SET));
        tests.add(createTest("testPlayerInventoryCanReceiveItems",
            ChronoDawnGameTestLogic.TEST_PLAYER_INVENTORY_CAN_RECEIVE_ITEMS));

        ChronoDawn.LOGGER.debug("Generated {} GameTest functions for Forge", tests.size());
        return tests;
    }

    private static TestFunction createTest(String name, Consumer<GameTestHelper> testFunc) {
        return new TestFunction(BATCH, name, TEMPLATE, Rotation.NONE, DEFAULT_TIMEOUT, 0L, true, testFunc);
    }
}
