package com.library.loan;

public class BookLoanService {
	// 사용 예시 저장 추후 삭제
	private LoanController loanController = new LoanController(); // 유저 대출 컨트롤러
	
	private AdminLoanController AdminloanController = new AdminLoanController(); // LoanDAO 인스턴스 생성

		//유저 대출 
		public void Loan() {
			//대출 매서드 호출
			loanController.execute("loan");
			
			//반납 매서드 호출
			loanController.execute("book_return");
			
			//내 대출 상태 확인
			loanController.execute("myloan");

	}
		//어드민 대출 확인
		public void AdminLoan() {
			// 전체 대출 현황 확인
			AdminloanController.execute("view_all_loans");
			
			//연채 확인
			AdminloanController.execute("view_overdue_loans");

	}
	
}
