package unisys.adm;

import unisys.core.Person;

/** External actor: shared Notification Service. */
public interface NotificationService {

    /**
     * Sends a message to a person.
     * @return false if the message could not be sent (the service logs it and retries later)
     */
    boolean send(Person recipient, String message);
}
