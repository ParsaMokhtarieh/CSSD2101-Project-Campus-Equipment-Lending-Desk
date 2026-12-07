
public class ShortTermKitPolicy implements LoanPolicy {

    @Override
    public int getLoanPeriodDays() {
        return 3;
    }

    @Override
    public boolean canBeBorrowed() {
        return true;
    }

    @Override
    public boolean canRenew() {
        return false;
    }

    @Override
    public String getPolicyName() {
        return "Short-Term Kit";
    }
}
