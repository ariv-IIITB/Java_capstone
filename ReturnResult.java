public class ReturnResult {
    private final int fine;
    private final Loan issuedTo;

    public ReturnResult(int fine, Loan issuedTo) {
        this.fine = fine;
        this.issuedTo = issuedTo;
    }

    public int getFine() {
        return fine;
    }

    public Loan getIssuedTo() {
        return issuedTo;
    }
}
