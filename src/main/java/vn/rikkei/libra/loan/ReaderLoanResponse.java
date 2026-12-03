package vn.rikkei.libra.loan;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record ReaderLoanResponse(Long id, Long bookId, String bookTitle, LocalDate borrowedAt,
                                 LocalDate dueDate, LocalDate returnedAt, Integer renewCount,
                                 LoanStatus status, long overdueDays, long lateFee) {

    public static ReaderLoanResponse from(Loan loan, LocalDate today) {
        LoanStatus status;
        long overdueDays;
        if (loan.getReturnedAt() != null) {
            status = LoanStatus.RETURNED;
            overdueDays = Math.max(0, ChronoUnit.DAYS.between(loan.getDueDate(), loan.getReturnedAt()));
        } else if (loan.getDueDate().isBefore(today)) {
            status = LoanStatus.OVERDUE;
            overdueDays = ChronoUnit.DAYS.between(loan.getDueDate(), today);
        } else {
            status = LoanStatus.ACTIVE;
            overdueDays = 0;
        }
        return new ReaderLoanResponse(loan.getId(), loan.getBook().getId(), loan.getBook().getTitle(),
                loan.getBorrowedAt(), loan.getDueDate(), loan.getReturnedAt(), loan.getRenewCount(),
                status, overdueDays, overdueDays * 5_000L);
    }
}
