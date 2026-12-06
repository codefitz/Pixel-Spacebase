package com.wafitz.pixelspacebase.items.equippablemodules;

import com.watabou.utils.Bundle;

public abstract class HunterScanner extends EquippableModule {

    private static final String PURCHASE_PRICE = "purchasePrice";
    private static final int FIRST_WORKSHOP_PRICE = 3000;

    private int purchasePrice;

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
