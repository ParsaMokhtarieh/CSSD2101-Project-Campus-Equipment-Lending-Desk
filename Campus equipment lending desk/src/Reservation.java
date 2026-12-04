import java.time.LocalDate;
import java.util.Objects;
public class Reservation {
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
    public Item getItem() {
        return item;
    }
    public Person getPerson() {
        return person;
    }
    public LocalDate getReservationDate() {
        return reservationDate;
    }
    public LocalDate getExpirationDate() {
        return expirationDate;
    }
    public Status getStatus() {
        return status;
    }
    // Checks whether the reservation is still within its valid period.
    public boolean isActive(LocalDate today) {
        if (today == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }
        return status == Status.ACTIVE
                && !today.isAfter(expirationDate);
    }
    // Cancels the reservation and releases the item.
    public void cancel() {
        if (status != Status.ACTIVE) {
            throw new IllegalStateException("Reservation is not active");
        }
        item.cancelReservation(person);
        status = Status.CANCELLED;
    }
    // Expires a reservation after its expiration date.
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
    // Marks a reservation as fulfilled after its owner borrows the item.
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

    @Override
    public String toString() {
        return "Item: " + item.getName() + " | Person: " + person.getName() + " | Reservation date: " + reservationDate
                + " | Expiration date: " + expirationDate + " | Status: " + status;
    }
}
