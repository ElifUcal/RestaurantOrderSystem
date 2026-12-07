package restaurant.payment;

import java.math.BigDecimal;
import java.time.LocalDate;

import restaurant.enums.PaymentMethod;
import restaurant.exception.PaymentFailedException;
import restaurant.model.Payment;

public class CreditCardPayment implements PaymentStrategy {

    private final BigDecimal availableLimit;
    private final boolean authorized;

    public CreditCardPayment(
            BigDecimal availableLimit,
            boolean authorized
    ) {

        if (availableLimit == null ||
                availableLimit.compareTo(BigDecimal.ZERO) < 0) {

            throw new PaymentFailedException(
                    "Invalid credit card limit."
            );
        }

        this.availableLimit = availableLimit;
        this.authorized = authorized;
    }

    @Override
    public Payment pay(
            BigDecimal amount,
            LocalDate paymentDate
    ) {

        Payment payment = new Payment(
                amount,
                PaymentMethod.CREDIT_CARD,
                paymentDate
        );

        if (!authorized) {
            throw new PaymentFailedException(
                    "Credit card payment was declined."
            );
        }

        if (availableLimit.compareTo(amount) < 0) {

            throw new PaymentFailedException(
                    "Insufficient credit card limit."
            );
        }

        return payment;
    }
}
