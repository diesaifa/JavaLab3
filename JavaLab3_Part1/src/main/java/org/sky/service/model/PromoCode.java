package org.sky.service.model;

import org.sky.service.exception.InvalidPromoCodeException;
import org.sky.service.exception.PromoCodeExpiredException;
import java.time.LocalDate;

public class PromoCode {
    private final String code;
    private final double discountPercent;
    private final LocalDate expirationDate;

    public PromoCode(String code, double discountPercent, LocalDate expirationDate) {
        if (code == null || !code.matches("[A-Za-z0-9_-]+")
                || !Double.isFinite(discountPercent)
                || discountPercent < 0 || discountPercent > 100
                || expirationDate == null) {
            throw new InvalidPromoCodeException("Некорректный промокод.");
        }
        this.code = code;
        this.discountPercent = discountPercent;
        this.expirationDate = expirationDate;
    }

    public String getCode() {
        return code;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public void checkExpiration() throws PromoCodeExpiredException {
        if (expirationDate.isBefore(LocalDate.now())) {
            throw new PromoCodeExpiredException("Срок действия промокода " + code + " истёк.");
        }
    }

    public double applyDiscount(double price) {
        return price * (1 - discountPercent / 100);
    }
}
