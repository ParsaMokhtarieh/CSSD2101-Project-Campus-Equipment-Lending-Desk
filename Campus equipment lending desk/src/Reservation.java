import java.time.LocalDate;
import java.util.Objects;

/**
 * A reservation that holds one item for one person for a period of time.
 * It keeps its status (ACTIVE, CANCELLED, FULFILLED or EXPIRED) so there is a history
 * of what happened to it.
 */
public class Reservation {

    /**
     * What has happened to the reservation so far.
     */
    public enum Status {
        ACTIVE,
        CANCELLED,
        FULFILLED,
        EXPIRED
    }
    private Item item;
    private Person person;
    private LocalDate reservationDate;
    private LocalDate expirationDate;
    private Status status;

    /**
     * Creates an ACTIVE reservation and reserves the item for the person.
     * @param item must not be null and must be available
     * @param person must not be null
     * @param reservationDate must not be null
     * @param expirationDate must not be null or before reservationDate
     * @throws IllegalArgumentException if item, person or a date is null, or expirationDate is before reservationDate
     * @throws IllegalStateException if the item is not available to reserve
     */
    public Reservation(Item item, Person person, LocalDate reservationDate, LocalDate expirationDate) {
        if (item == null || person == null) {
            throw new IllegalArgumentException("Item and person are required");
        }
        if (reservationDate == null || expirationDate == null) {
            throw new IllegalArgumentException("Reservation dates are required");
        }
        if (expirationDate.isBefore(reservationDate)) {
            throw new IllegalArgumentException("Expiration date cannot be before reservation date");
        }
        this.item = item;
        this.person = person;
        this.reservationDate = reservationDate;
        this.expirationDate = expirationDate;
        this.status = Status.ACTIVE;
        // Reserve the item for the selected person.
        item.reserve(person);
    }

    /**
     * Rebuilds a saved reservation as it was, keeping its saved status, without changing the item.
     * Used only when loading saved data.
     * @param item must not be null
     * @param person must not be null
     * @param reservationDate must not be null
     * @param expirationDate must not be null or before reservationDate
     * @param status must not be null
     * @throws IllegalArgumentException if any argument is null, or expirationDate is before reservationDate
     */
    private Reservation(Item item, Person person, LocalDate reservationDate,
                        LocalDate expirationDate, Status status) {
        if (item == null || person == null || status == null) {
            throw new IllegalArgumentException("Item, person and status are required");
        }
        if (reservationDate == null || expirationDate == null) {
            throw new IllegalArgumentException("Reservation dates are required");
        }
        if (expirationDate.isBefore(reservationDate)) {
            throw new IllegalArgumentException("Expiration date cannot be before reservation date");
        }
        this.item = item;
        this.person = person;
        this.reservationDate = reservationDate;
        this.expirationDate = expirationDate;
        this.status = status;
    }

    /**
     * Makes a reservation from saved data. Used only when loading saved data.
     * @param item must not be null
     * @param person must not be null
     * @param reservationDate must not be null
     * @param expirationDate must not be null or before reservationDate
     * @param status must not be null
     * @throws IllegalArgumentException if any argument is null, or expirationDate is before reservationDate
     * @return the restored reservation
     */
    static Reservation restore(Item item, Person person, LocalDate reservationDate,
                               LocalDate expirationDate, Status status) {
        return new Reservation(item, person, reservationDate, expirationDate, status);
    }

    /**
     * Gets the reserved item.
     * @return the reserved item
     */
    public Item getItem() {
        return item;
    }

    /**
     * Gets the person who made the reservation.
     * @return the person
     */
    public Person getPerson() {
        return person;
    }

    /**
     * Gets the day the reservation starts.
     * @return the reservation date
     */
    public LocalDate getReservationDate() {
        return reservationDate;
    }

    /**
     * Gets the last day the reservation is valid.
     * @return the expiration date
     */
    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    /**
     * Gets the current status of the reservation.
     * @return the status
     */
    public Status getStatus() {
        return status;
    }

    /**
     * Checks whether the reservation is still ACTIVE and not past its expiration date.
     * The expiration date itself still counts as valid.
     * @param today must not be null
     * @throws IllegalArgumentException if today is null
     * @return true if the status is ACTIVE and today is not after the expiration date
     */
    public boolean isActive(LocalDate today) {
        if (today == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }
        return status == Status.ACTIVE
                && !today.isAfter(expirationDate);
    }

    /**
     * Cancels the reservation and releases the item so it is available again.
     * @throws IllegalStateException if the reservation is not ACTIVE
     */
    public void cancel() {
        if (status != Status.ACTIVE) {
            throw new IllegalStateException("Reservation is not active");
        }
        item.cancelReservation(person);
        status = Status.CANCELLED;
    }

    /**
     * Expires the reservation after its expiration date and releases the item.
     * @param today must not be null and must be after the expiration date
     * @throws IllegalArgumentException if today is null
     * @throws IllegalStateException if the reservation is not ACTIVE, or has not expired yet
     */
    public void expire(LocalDate today) {
        if (today == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }
        if (status != Status.ACTIVE) {
            throw new IllegalStateException("Reservation is not active");
        }
        if (!today.isAfter(expirationDate)) {
            throw new IllegalStateException("Reservation has not expired yet");
        }
        item.cancelReservation(person);
        status = Status.EXPIRED;
    }

    /**
     * Marks the reservation as FULFILLED after its owner borrows the item.
     * @param loan must not be null, must be for this item and this person, and its loan date
     * must be inside the reservation dates
     * @throws IllegalStateException if the reservation is not ACTIVE
     * @throws IllegalArgumentException if loan is null, is for a different item or person,
     * or its loan date is outside the reservation dates
     */
    public void fulfill(Loan loan) {
        if (status != Status.ACTIVE) {
            throw new IllegalStateException("Reservation is not active");
        }
        if (loan == null) {
            throw new IllegalArgumentException("Loan cannot be null");
        }
        if (!loan.getItem().equals(item) || !loan.getBorrower().equals(person)) {
            throw new IllegalArgumentException("Loan does not match this reservation");
        }
        if (loan.getLoanDate().isBefore(reservationDate) || loan.getLoanDate().isAfter(expirationDate)) {
            throw new IllegalArgumentException("Loan date is outside the reservation period");
        }
        status = Status.FULFILLED;
    }

    /**
     * Describes the reservation on one line for printing.
     * @return the item name, person name, dates and status
     */
    @Override
    public String toString() {
        return "Item: " + item.getName() + " | Person: " + person.getName() + " | Reservation date: " + reservationDate
                + " | Expiration date: " + expirationDate + " | Status: " + status;
    }
}
