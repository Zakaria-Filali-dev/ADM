package unisys.adm;

import unisys.core.Person;

/** External actor: shared Payment Gateway (CCP / Edahabia). */
public interface PaymentGateway {

    /** @return true if the payment was accepted */
    boolean charge(Person payer, double amount);
}
