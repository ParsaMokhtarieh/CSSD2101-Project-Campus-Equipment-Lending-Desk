
public interface LoanPolicy {

    int getLoanPeriodDays();

    boolean canBeBorrowed();

    boolean canRenew();

    String getPolicyName();
}
