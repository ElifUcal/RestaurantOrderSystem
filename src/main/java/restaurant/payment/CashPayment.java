package restaurant.payment;

import java.math.BigDecimal;
import java.time.LocalDate;

import restaurant.enums.PaymentMethod;
import restaurant.exception.PaymentFailedException;
import restaurant.model.Payment;

public class CashPayment implements PaymentStrategy {

    private final BigDecimal receivedAmount;

    public CashPayment(BigDecimal receivedAmount) {

        if (receivedAmount == null ||
                receivedAmount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new PaymentFailedException(
                    "Received cash must be positive."
            );
        }

        this.receivedAmount = receivedAmount;
    }

    @Override
    public Payment pay(
            BigDecimal amount,
            LocalDate paymentDate
    ) {

        Payment payment = new Payment(
                amount,
                PaymentMethod.CASH,
                paymentDate
        );

        if (receivedAmount.compareTo(amount) < 0) {

            throw new PaymentFailedException(
                    "Insufficient cash."
            );
        }

        return payment;
    }
}
