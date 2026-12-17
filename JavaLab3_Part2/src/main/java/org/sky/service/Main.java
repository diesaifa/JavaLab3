package org.sky.service;

import net.datafaker.Faker;
import org.sky.service.billing.CloudManager;
import org.sky.service.exception.*;
import org.sky.service.model.*;
import org.sky.service.service.impl.EmailNotification;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        CloudManager manager = new CloudManager(new EmailNotification());
        generateSubscriptions(manager);

        System.out.println("Сгенерировано подписок: " + manager.getSubscriptionsCount());

        double minimumPrice = 3000;
        List<CloudStorage> vipClients = manager.findVipClients(minimumPrice);
        System.out.printf("%nVIP-клиенты (стоимость выше %.2f руб.): %d%n",
                minimumPrice, vipClients.size());
        vipClients.stream().limit(5).forEach(sub ->
                System.out.printf("%s — %s, %.2f руб.%n",
                        sub.getName(), sub.getStorageSize(), sub.calculateBillingPrice()));

        System.out.printf("%nОбщая стоимость подписок: %.2f руб.%n",
                manager.calculateTotalRevenue());
        System.out.println("Количество подписок тарифа 100 ГБ: " + manager.countByTariff("100 ГБ"));
        System.out.println("Количество подписок тарифа 512 ГБ: " + manager.countByTariff("512 ГБ"));
        System.out.println("Количество подписок тарифа 2 ТБ: " + manager.countByTariff("2 ТБ"));
    }

    private static void generateSubscriptions(CloudManager manager) {
        Faker faker = new Faker();
        Random random = new Random();
        String[] tariffs = {"100 ГБ", "512 ГБ", "2 ТБ"};

        // Счётчик увеличивается только при успешной регистрации уникального Email.
        while (manager.getSubscriptionsCount() < 50) {
            String name = faker.name().fullName();
            String email = faker.internet().emailAddress();
            String tariff = tariffs[random.nextInt(tariffs.length)];
            double basePrice = 500;
            double balance = 30000;

            CloudStorage sub;
            if (random.nextBoolean()) {
                // Builder Lombok: создание объекта по именам параметров.
                sub = UserSubscription.builder()
                        .name(name)
                        .basePrice(basePrice)
                        .storageSize(tariff)
                        .balance(balance)
                        .build();
            } else {
                sub = CorporateSubscription.builder()
                        .name(name)
                        .basePrice(basePrice)
                        .storageSize(tariff)
                        .balance(balance)
                        .activeLicensesCount(1 + random.nextInt(5))
                        .build();
            }

            // Случайный набор опций.
            if (random.nextBoolean()) {
                sub.addOption(new BackupOption("Резервное копирование", 100, 1 + random.nextInt(3)));
            }
            if (random.nextBoolean()) {
                sub.addOption(new BackupOption("Хранение дополнительных копий", 200));
            }

            try {
                if (random.nextBoolean()) {
                    sub.addPromo(new PromoCode("SAVE10", 10, LocalDate.now().plusDays(30)));
                }
                manager.registerSubscription(email, sub);
            } catch (DuplicateSubscriptionException | InvalidEmailException e) {
                // Если Faker создал повторный или некорректный адрес, берём следующий.
                System.out.println("Пропущена запись: " + e.getMessage());
            } catch (PromoCodeExpiredException e) {
                throw new IllegalStateException("Ошибка генерации промокода.", e);
            }
        }
    }
}
