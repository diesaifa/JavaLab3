package org.sky.service.model;

import lombok.Getter;
import lombok.ToString;

// Дополнительная услуга с учётом частоты резервного копирования.
@Getter
@ToString
public class BackupOption {
    private final String name;
    private final double price;
    private final int frequency;

    public BackupOption(String name, double price) {
        this(name, price, 1);
    }

    public BackupOption(String name, double price, int frequency) {
        if (name == null || name.isBlank() || !Double.isFinite(price)
                || price < 0 || frequency <= 0) {
            throw new IllegalArgumentException("Некорректные параметры услуги.");
        }
        this.name = name;
        this.price = price;
        this.frequency = frequency;
    }

    public double calculatePrice() {
        return price * frequency;
    }
}
