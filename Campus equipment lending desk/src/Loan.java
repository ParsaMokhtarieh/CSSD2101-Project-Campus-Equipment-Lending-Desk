import java.time.LocalDate;
import java.util.Objects;
public class Loan {

    private Item item;
    private Person borrower;
    private LocalDate loanDate;
    private LocalDate dueDate;
    private LocalDate returnedDate;

    public Loan(Item item, Person borrower, LocalDate loanDate, LocalDate dueDate) {
        if (item == null || borrower == null) {
            throw new IllegalArgumentException("Item and borrower are required");
        }
        if (loanDate == null || dueDate == null) {
            throw new IllegalArgumentException("Loan dates are required");
        }
        if (!dueDate.isAfter(loanDate)) {
            throw new IllegalArgumentException("Due date must be after loan date");
        }
        this.item = item;
        this.borrower = borrower;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returnedDate = null;
        // Borrowing changes the item's status.
        item.borrow(borrower);
    }
    public Item getItem() {
        return item;
    }
    public Person getBorrower() {
        return borrower;
    }
    public LocalDate getLoanDate() {
        return loanDate;
    }
    public LocalDate getDueDate() {
        return dueDate;
    }
    public LocalDate getReturnedDate() {
        return returnedDate;
    }
    // A loan is active until the item has been returned.
    public boolean isActive() {
        return returnedDate == null;
    }
    // A loan is overdue if it is active and today's date is after its due date.
    public boolean isOverdue(LocalDate today) {

        if (today == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }
        return isActive() && today.isAfter(dueDate);
    }
    // Records the return and updates the item's status.
    public void returnLoan(LocalDate returnDate) {
        if (returnDate == null) {
            throw new IllegalArgumentException("Return date cannot be null");
        }
        if (!isActive()) {
            throw new IllegalStateException("Loan has already been returned");
        }
        if (returnDate.isBefore(loanDate)) {
            throw new IllegalArgumentException("Return date cannot be before loan date");
        }
        item.returnItem();
        returnedDate = returnDate;
    }
    @Override
    public String toString() {
        return "Item: " + item.getName() + " | Borrower: " + borrower.getName()
                + " | Loan date: " + loanDate + " | Due date: " + dueDate + " | Returned: " + returnedDate;
    }
}
