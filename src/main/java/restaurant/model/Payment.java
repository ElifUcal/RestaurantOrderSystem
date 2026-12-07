package restaurant.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import restaurant.enums.PaymentMethod;
import restaurant.exception.PaymentFailedException;

public class Payment {

    private final BigDecimal amount;
    private final PaymentMethod method;
    private final LocalDate paymentDate;

    public Payment(
            BigDecimal amount,
            PaymentMethod method,
            LocalDate paymentDate
    ) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new PaymentFailedException(
                    "Payment amount must be positive."
            );
        }

        if (method == null) {
            throw new PaymentFailedException(
                    "Payment method cannot be null."
            );
        }

        if (paymentDate == null) {
            throw new PaymentFailedException(
                    "Payment date cannot be null."
            );
        }

        this.amount = amount;
        this.method = method;
        this.paymentDate = paymentDate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }
}
