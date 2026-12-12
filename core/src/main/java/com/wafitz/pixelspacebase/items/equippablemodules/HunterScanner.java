package com.wafitz.pixelspacebase.items.equippablemodules;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.EquipableItem;
import com.watabou.utils.Bundle;

public abstract class HunterScanner extends EquippableModule {

    private static final String PURCHASE_PRICE = "purchasePrice";
    private static final int FIRST_WORKSHOP_PRICE = 3000;

    private int purchasePrice;

    public static boolean active(Class<? extends HunterScanner> type) {
        Hero hero = SpacebaseRun.hero;
        return hero != null && SpacebaseRun.level != null && !SpacebaseRun.level.floorBreakerOn
                && hero.belongings.armor != null && hero.belongings.armor.hasHunterTracking()
                && (working(hero.belongings.misc1, type) || working(hero.belongings.misc2, type));
    }

    private static boolean working(EquipableItem item, Class<? extends HunterScanner> type) {
        return type.isInstance(item) && !item.malfunctioning;
    }

    @Override
    protected ModuleBuff passiveBuff() {
        return new ScannerLink();
    }

    public class ScannerLink extends ModuleBuff {
        @Override
        public boolean act() {
            spend(TICK);
            return true;
        }
    }

    @Override
    public int cost() {
        // Workshop fabrication multiplies this base price by floor progression.
        return 200;
    }

    public void recordPurchasePrice(int price) {
        purchasePrice = price;
    }

    @Override
    public int resaleValue() {
        return (purchasePrice > 0 ? purchasePrice : FIRST_WORKSHOP_PRICE) / 2;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(PURCHASE_PRICE, purchasePrice);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        purchasePrice = bundle.getInt(PURCHASE_PRICE);
    }
}
