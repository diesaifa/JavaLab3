package org.sky.service.model;

import lombok.Getter;
import lombok.ToString;
import lombok.Builder;

@Getter
@ToString(callSuper = true)
public class UserSubscription extends CloudStorage {
    @Builder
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
