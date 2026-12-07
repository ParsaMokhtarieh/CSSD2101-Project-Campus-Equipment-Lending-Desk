
public class RegularLoanPolicy implements LoanPolicy {

    @Override
    public int getLoanPeriodDays() {
        return 14;
    }

    @Override
    public boolean canBeBorrowed() {
        return true;
    }

    @Override
    public boolean canRenew() {
        return true;
    }

    @Override
    public String getPolicyName() {
        return "Regular Equipment";
    }
}
