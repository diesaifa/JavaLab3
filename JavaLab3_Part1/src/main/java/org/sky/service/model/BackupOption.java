package org.sky.service.model;

// Дополнительная услуга с учётом частоты резервного копирования.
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

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getFrequency() {
        return frequency;
    }

    public double calculatePrice() {
        return price * frequency;
    }
}
