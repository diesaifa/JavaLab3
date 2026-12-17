package org.sky.service.model;

public class UserSubscription extends CloudStorage {
    public UserSubscription(String name, double basePrice, String storageSize, double balance) {
        super(name, basePrice, storageSize, balance);
    }

    @Override
    public double calculateBillingPrice() {
        double price = calculateTariffPrice();
        for (BackupOption option : getAppliedOptions()) {
            price += option.calculatePrice();
        }
        return applyPromos(price);
    }
}
