package com.wafitz.pixelspacebase.items;

import com.wafitz.pixelspacebase.actors.hero.Hero;
import org.junit.Test;

import static org.junit.Assert.*;

public class TorchTest {
    @Test
    public void reloadsOnlyWhenLightingAnEmptyTorch() {
        Hero hero = new Hero();
        Torch torch = new Torch();
        TorchBattery battery = new TorchBattery();
        battery.quantity(2);
        hero.belongings.backpack.items.add(battery);

        for (int remaining = 2; remaining > 0; remaining--) {
            assertTrue(torch.useCharge(hero));
            assertTrue(torch.useCharge(hero));
            assertTrue(torch.useCharge(hero));
            assertEquals(0, torch.batteryCharge());
            assertEquals(remaining, battery.quantity());
        }
        assertTrue(torch.useCharge(hero));
        assertEquals(2, torch.batteryCharge());
        assertNull(hero.belongings.getItem(TorchBattery.class));
        assertTrue(torch.useCharge(hero));
        assertTrue(torch.useCharge(hero));
        assertFalse(torch.useCharge(hero));
        assertEquals(0, torch.batteryCharge());
    }
}
