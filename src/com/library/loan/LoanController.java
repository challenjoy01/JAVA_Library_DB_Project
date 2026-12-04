package com.library.loan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.library.account.AccountController;
import com.library.connection.UseDB;

public class LoanController extends UseDB {
	
	private Scanner s = new Scanner(System.in);// 스캐너

	public void execute(String job)
	{
		super.execute(job);
	}

	
	protected void doExecute(Connection conn, String job) {
		try {
			switch (job) {
				case "myloan" : myloan_process(conn); break;
				case "loan": loan_process(conn); break;
				case "book_return": return_process(conn); break;
				default:
					System.out.println("알 수 없는 작업: " + job);
					break;
			}
			
		} catch (SQLException e) {
			System.out.println("DB 처리 중 오류 발생");
			e.printStackTrace();
		}
	}

	
	//책 대출 프로세스--------------------------------------------------
	private void loan_process(Connection conn) throws SQLException {
		
		while (true) {
		List<BookInfoDTO> BookInfoList = new ArrayList<>(); //도서 종류 객체 리스트
		
		System.out.print("대출 할 책를 검색해주세요.(예: 책이름, 저자, 도서ID, 출판사, 분류코드) >> ");
		String keywordLine = s.nextLine().trim(); //좌우 공백 제거
		String cleanKeyword = keywordLine.replaceAll("\\s+", "");// 중간 공백도 제거.
		//System.out.println("입력값 확인: [" + keywordLine + "]");

		if (cleanKeyword.isEmpty()) {
		    System.out.println("검색어를 입력해주세요.");
		    continue;
		}
		
		if (cleanKeyword.length() < 2) {
	        System.out.println("검색어는 공백 제외 2글자 이상 입력해 주세요.");
	        continue;
	    }
		// 입력한 값으로 책 정보 태이블에서 조회
		String sql = "SELECT b.book_id, b.title, b.author, b.publisher "
		           + "FROM book_info b "
		           + "LEFT JOIN book_category c ON b.category_code = c.category_code "
		           + "WHERE b.book_id = ? "
		           + "OR REPLACE(b.title, ' ', '') LIKE ? "
		           + "OR REPLACE(b.author, ' ', '') LIKE ? "
		           + "OR REPLACE(b.publisher, ' ', '') LIKE ? "
		           + "OR REPLACE(c.category_name, ' ', '') LIKE ?";
		
		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			String searchKeyword = "%" + cleanKeyword + "%";
			
			pstmt.setString(1, searchKeyword);
			pstmt.setString(2, searchKeyword);
			pstmt.setString(3, searchKeyword);
			pstmt.setString(4, searchKeyword);
			pstmt.setString(5, searchKeyword);
			
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				BookInfoDTO dto = new BookInfoDTO();
                dto.setBook_id(rs.getString("book_id"));
                dto.setTitle(rs.getString("title"));
                dto.setAuthor(rs.getString("author"));
                dto.setPublisher(rs.getString("publisher"));
                
                BookInfoList.add(dto);
			}
		}
		//일치하는 책이 없으면 재검색 할지 물음.
		if(BookInfoList.isEmpty()) {
			System.out.print("일치하는 도서가 없습니다, 재검색 하시겠습니까? (y/n) ");
			String answer = s.nextLine();
		    if (answer.equalsIgnoreCase("y")) {
		    	continue;
		    }else {
		    	return;
		    }
		}

		// 검색 내용이 있으면 for문으로 출력함.
		int choice = 0;
		boolean flag = true;
		while(flag) {
        System.out.println("===== 검색 결과 =====");
	    for (int i = 0; i < BookInfoList.size(); i++) {
	        BookInfoDTO book = BookInfoList.get(i);
	        System.out.println("검색 번호 : [ " + (i + 1) + " ] . [" + book.getBook_id() + "] 제목 : " 
	        + book.getTitle() + " | 저자 : " + book.getAuthor() +" | 출판사 : " + book.getPublisher());
	    }

		System.out.print("대출할 검색 번호를 선택하세요.예 1, 2 | 검색종료시 (x) >> ");
		String input = s.nextLine().trim();

	    if (input.equalsIgnoreCase("x")) {
	        System.out.println("대출이 취소되었습니다.");
	        return;
	    }
		
		try {
		    choice = Integer.parseInt(input);
		} catch (NumberFormatException e) {
		    System.out.println("숫자만 입력해야 합니다.");
		    continue;
		}

		if (choice < 1 || choice > BookInfoList.size()) {
		    System.out.println("잘못된 번호입니다.");
		    continue;
		}
		flag = false;
		}
		// 번호를 입력 받고 그 번호에 맞는 리스트값을 가져옴.
		// 위에서 선택한 북정보를 저장함.
		BookInfoDTO selectedBook = BookInfoList.get(choice - 1);
     
		// 실물 도서가 대출 가능한 상태인지 먼저 확인 및 배정
		// sql문 수정했습니다. //DBMS_RANDOM.VALUE : 무작위 정렬로 실물 도서중 랜덤으로 배정합니다.
		//SELECT T.physical_book_id FROM 
		//(
		//SELECT p.physical_book_id FROM physical_book p WHERE p.book_id = "선택한 도서 아이디."
		//AND
		//(SELECT COUNT(*) FROM book_loan l WHERE l.physical_book_id = p.physical_book_id) = 0 ORDER BY DBMS_RANDOM.VALUE
		//)T
		//WHERE ROWNUM = 1;
		
		String p_Sql = "SELECT T.physical_book_id"
	             + " FROM ("
	             + " SELECT p.physical_book_id"
	             + " FROM physical_book p"
	             + " WHERE p.book_id = ?" //선택한 실물 도서 종류 아이디. 와 동일한 실물책 목록을 찾아옴.
	             + " AND"
	             + " (SELECT COUNT(*)" //선택한 실물책을 대출테이블과 비교해 대출 가능한지 검색 하는 서브쿼리.
	             + " FROM book_loan l"
	             + " WHERE l.physical_book_id = p.physical_book_id"
	             + ") = 0"
	             + " ORDER BY DBMS_RANDOM.VALUE" //비교해서 나온 대출 가능한 실물책을 랜덤 정렬함.
	             + ")T" // 위에 서브퀴리를 하나에 테이블로 사용함.
	             + " WHERE ROWNUM = 1"; //랜덤 정렬한 도서중 가장 위쪽 도서를 대출시킴.
		
		//위에서 정해진 실물 책에 아이디를 저장하는 과정.
	    String physical_book_id;  

	    
	    try (PreparedStatement pstmt = conn.prepareStatement(p_Sql)) {
	        pstmt.setString(1, selectedBook.getBook_id());
	
	        try (ResultSet rs = pstmt.executeQuery()) {
	            if (rs.next()) {
	                physical_book_id = rs.getString("physical_book_id");
	            } else {
	            	//만약 아무값도 없다는건 실물도서가 다 대출상태인 상태 재검색 할지 물어봄.
	                System.out.println("[" + selectedBook.getTitle() + "] 도서는 현재 모두 대출 중이거나 보유 재고가 없습니다.");
	                System.out.print("다른 도서를 다시 검색하시겠습니까? (y/n) : ");
	                String retry = s.nextLine().trim();
	                
	                if (retry.equalsIgnoreCase("y")) {
	                    continue; 
	                } else {
	                    System.out.println("대출을 종료합니다.");
	                    return;
	                }
	            }
	        }
	    }
	    
	    //실물 책 확보가 끝난 뒤에 최종 대출 여부 확인
	    System.out.println("대출 도서 : [" + selectedBook.getBook_id() + "] " + selectedBook.getTitle());
	    System.out.print("해당 책을 빌리시겠습니까? (y/n) : ");
	    String answer = s.nextLine();
	    
	    //대소문자 달라도 철자 일치면 true반환
	    if (!answer.equalsIgnoreCase("y")) {
	        System.out.println("대출이 취소되었습니다.");
	        return;
	    }
	    
	    // book_loan 테이블에 대출 기록 저장 (현재 일자: SYSDATE, 반납 예정일: SYSDATE + 7)
	    // 현재 아이디를 기반으로 맴버넘버를 찾는 sql문
	    String currentUserId = AccountController.getUserID();
	    String memberFindSql = "select member_number from member where user_id = ?";
	    int mem_no;
	    //인서트문으로 대출테이블에 넣어줍니다.
	    String insertSql = "INSERT INTO book_loan (physical_book_id, member_number, loan_date, return_date) "
	            			+ "VALUES (?, ?, SYSDATE, SYSDATE + 7)";
	    
	    try (PreparedStatement pstmt = conn.prepareStatement(memberFindSql)) {
	        pstmt.setString(1, currentUserId);
	
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	        	mem_no = rs.getInt("member_number");
	        } else {
	            System.out.println("로그인/맴버 db접속 오류");
	            return;
	        }

	    }
	
	    try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
	        pstmt.setString(1, physical_book_id);
	        pstmt.setInt(2, mem_no);
	        
	        int result = pstmt.executeUpdate();
	        if (result > 0) {
	            System.out.println("대출이 완료되었습니다! (실물 도서 ID : " + physical_book_id + ", 대출 기간 : 7일)");
	        } else {
	            System.out.println("대출 처리 중 오류가 발생했습니다. 회원 정보를 확인해주세요.");
	        	}
	    }
	    break;
		}
	}
	
	
	

	// 도서 반납 프로세스 (delete 방식)--------------------------------------------------
	// 반납하는 상황은 일단 현제 내 대출 상황을 먼저 확인후 아래 매서드에서 리스트를 받아 그 리스트에 mem_no을 통해 책을 반납함.
	private void return_process(Connection conn) throws SQLException {
	    List<String[]> totalList = getMyLoanList(conn);
	    if (totalList == null) {
	        return;
	    }
	    while(true) {
		    System.out.print("반납할 번호를 선택하세요 | 반납 취소시 (x)>> ");
		    
		    String input;
		    
		    input = s.nextLine().trim();; 
		    
		    if (input.equalsIgnoreCase("x")) {
		        System.out.println("반납이 취소되었습니다.");
		        return;
		    }
		    //choico로 리스트 번호를 찾음.
		    int choice = 0;
			try {
				choice = Integer.parseInt(input);
			} catch (NumberFormatException e) {
			    System.out.println("숫자만 입력해야 합니다.");
			    continue; 
			}
			
			if (choice < 1 || choice > totalList.size()) {
			    System.out.println("잘못된 번호입니다.");
			    continue; 
			}
			// 리스트는 0부터 시작하는데 화면에 표시되는 숫자는 1부터 시작하기때문에 실제 데이테에 접근하기위해 -1을 해줌. 
		    String PhysicalId = totalList.get(choice - 1)[0];
		    String Title = totalList.get(choice - 1)[1];

		    String deleteSql = "DELETE FROM book_loan WHERE physical_book_id = ?";
		    try (PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {
		        // 실물 책 아이디를 찾아 delete해줌.
		    	pstmt.setString(1, PhysicalId);
		        
		        int result = pstmt.executeUpdate();
		        if (result > 0) {
		            System.out.println("[" + Title + "] 도서가 정상적으로 반납되었습니다.");
		        } else {
		            System.out.println("반납 처리에 실패했습니다.");
		        }
		    }
		    return;
	    }
	}
	
	
	// 내 대출상태 확인 프로세스 --------------------------------------------------
	// 아래 메서드를 출력해주면 내 대출 상태 확인 가능함.
	private void myloan_process(Connection conn) throws SQLException {
		getMyLoanList(conn);
	}
	
	
	// 내 대출상태 확인 프로세스와 반납 프로세스 코드가 비슷하여 모듈화 했습니다.
	// 회원 확인 후 대출/연체 목록 조회 및 출력 하고 통합 리스트 반환
	// 실패하거나 대출 목록이 없으면 null 반환 하는 매서드
	private List<String[]> getMyLoanList(Connection conn) throws SQLException {
	    // 유저 id로 현재 멤버넘버를 찾는 sql
	    String currentUserId = AccountController.getUserID();
	    String memberFindSql = "SELECT member_number FROM member WHERE user_id = ?";
	    int mem_no = -1;

	    try (PreparedStatement pstmt = conn.prepareStatement(memberFindSql)) {
	        pstmt.setString(1, currentUserId);

	        try (ResultSet rs = pstmt.executeQuery()) {
	            if (rs.next()) {
	                mem_no = rs.getInt("member_number");
	            } else {
	                System.out.println("로그인/멤버 db접속 오류");
	                return null;
	            }
	        }
	    }

	    // 현재 로그인한 회원의 대출 목록 조회
	    String listSql = "SELECT l.physical_book_id, b.title, "
	            + "TO_CHAR(l.loan_date, 'YYYY-MM-DD') AS loan_dt, "
	            + "TO_CHAR(l.return_date, 'YYYY-MM-DD') AS return_dt "
	            + "FROM book_loan l "
	            + "JOIN physical_book p ON l.physical_book_id = p.physical_book_id "
	            + "JOIN book_info b ON p.book_id = b.book_id "
	            + "WHERE l.member_number = ? "
	            + "ORDER BY l.loan_date";
	    //대출 목록 리스트
	    List<String[]> loanedList = new ArrayList<>();
	    //연채 목록 리스트
	    List<String[]> loanedOverdueList = new ArrayList<>();
	    int overdueDays = 0;
	    
	    try (PreparedStatement pstmt = conn.prepareStatement(listSql)) {
	        pstmt.setInt(1, mem_no);
	        try (ResultSet rs = pstmt.executeQuery()) {
	            while (rs.next()) {
	            	// 반납일자 저장
	                String rd = rs.getString("return_dt");
	                // 반납일자를 로컬 데이트 타입으로 파싱.
	                LocalDate dueDate = LocalDate.parse(rd);
	                // 현재 일자를 저장
	                LocalDate today = LocalDate.now();
	                // 현재 일자와 반납일자를 계산해 . 0보다 크면 연체 테이블에 // 0보다 작으면 현재 대출 테이블에 넣어줌.
	                overdueDays = (int) ChronoUnit.DAYS.between(dueDate, today);
	                String[] row = new String[] {
	                    rs.getString("physical_book_id"),
	                    rs.getString("title"),
	                    rs.getString("loan_dt"),
	                    rs.getString("return_dt"),
	                    String.valueOf(overdueDays)// 연체 일수도 리스트에 저장
	                };
	                
	                if (overdueDays > 0) {
	                    loanedOverdueList.add(row);
	                } else {
	                    loanedList.add(row);
	                }
	            }
	        }
	    }
	    // 둘다 비어 있다면. 대출 도서가 없는 상태.
	    if (loanedList.isEmpty() && loanedOverdueList.isEmpty()) {
	        System.out.println("현재 대출 중인 도서가 없습니다.");
	        return null;
	    }
	    
	    // j를 rlw
	    int j = 1;
	    if (!loanedOverdueList.isEmpty()) {
	        System.out.println("===== 현재 연체 도서 목록 =====");
	        for (int i = 0; i < loanedOverdueList.size(); i++) {
	            String[] item = loanedOverdueList.get(i);
	            System.out.println("연채 기간 : " +item[4] +"일 번호 : [ " + j + " ] [" + item[0] + "] "
	                    + " (대출일: " + item[2] + " / 반납예정일: " + item[3] + ")" + " 책 이름 : "+ item[1]);
	            j = j + 1;
	        }
	    }

	    if (!loanedList.isEmpty()) {
	        System.out.println("===== 현재 대출 중인 도서 목록 =====");
	        for (int i = 0; i < loanedList.size(); i++) {
	            String[] item = loanedList.get(i);
	            System.out.println("번호 : [ " + j + " ] [" + item[0] + "] "
	                    + " (대출일: " + item[2] + " / 반납예정일: " + item[3] + ")" + " 책 이름 : "+ item[1]);
	            j = j + 1;
	        }
	    }

	    // 연체 리스트와 일반 대출 리스트 하나로 합침
	    loanedOverdueList.addAll(loanedList);
	    return loanedOverdueList;
	}
}

