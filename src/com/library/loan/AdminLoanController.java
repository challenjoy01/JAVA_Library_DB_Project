package com.library.loan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import com.library.connection.UseDB;

	public class AdminLoanController extends UseDB {
	
		public void execute(String job)
		{
			super.execute(job);
		}

		
		protected void doExecute(Connection conn, String job) {
			try {
				switch (job) {
					case "view_all_loans": view_all_loans_process(conn); break;
					case "view_overdue_loans": view_all_overdue_process(conn); break;
					default:
						System.out.println("알 수 없는 작업: " + job);
						break;
				}
				
			} catch (SQLException e) {
				System.out.println("DB 처리 중 오류 발생");
				e.printStackTrace();
			}
		}

		// 전체적으로 sql문 개선
		
		// 어드민이 관리하기 편하도록 대출 연체 상태나 유저 정보를 한눈에 보기에위해 다양한 테이블에 조인해 정보 출력합니다.
		// 전체 대출 목록 확인 --------------------------------------------------
		private void view_all_loans_process(Connection conn) throws SQLException {
			// 북인포에 이름이 있다보니
			String listSql = "SELECT l.physical_book_id, "
                    + "       TO_CHAR(l.loan_date, 'YYYY-MM-DD') AS loan_dt, "
                    + "       TO_CHAR(l.return_date, 'YYYY-MM-DD') AS return_dt, "
                    + "       i.title, "
                    + "       m.user_name, "
                    + "       m.user_id "
                    + "FROM book_loan l "
                    + "JOIN physical_book b ON l.physical_book_id = b.physical_book_id "
                    + "JOIN book_info i ON i.book_id = b.book_id "
                    + "JOIN member m ON l.member_number = m.member_number "
                    + "ORDER BY l.loan_date";
		        
		    List<String[]> loanedList = new ArrayList<>();

		    try (PreparedStatement pstmt = conn.prepareStatement(listSql);
		         ResultSet rs = pstmt.executeQuery()) {
		        while (rs.next()) {
		            loanedList.add(new String[] {
		                rs.getString("physical_book_id"),
		                rs.getString("title"),
		                rs.getString("loan_dt"),
		                rs.getString("return_dt"),
		                rs.getString("user_name"),     
	                    rs.getString("user_id")       
		            });
		        }
		    }

		    if (loanedList.isEmpty()) {
		        System.out.println("현재 대출 중인 도서가 없습니다.");
		        return;
		    }
		    
		    System.out.println("===== 현재 대출 중인 도서 목록 =====");
		    for (int i = 0; i < loanedList.size(); i++) {
	            String[] item = loanedList.get(i);
	            System.out.println("번호 : [ " + (i + 1) + " ] [" + item[0] + "] "
	                    + "대출자: " + item[4] + "(" + item[5] + ") | "
	                    + "책 이름: " + item[1]
	                    + " (대출일: " + item[2] + " / 반납예정일: " + item[3] + ")");
	        }
		}
		
		

		// 전체 연체 목록 확인 --------------------------------------------------
		private void view_all_overdue_process(Connection conn) throws SQLException {
			// NVL NULL값을 다른글자로 에쁘게 바꿔줌.
			String overdueSql = "SELECT l.physical_book_id, "
                    + "       TO_CHAR(l.loan_date, 'YYYY-MM-DD') AS loan_dt, "
                    + "       TO_CHAR(l.return_date, 'YYYY-MM-DD') AS return_dt, "
                    + "       i.title, "
                    + "       m.user_name, "
                    + "       m.user_id, "
                    + "       NVL(m.phone, '미등록') AS phone "
                    + "FROM book_loan l "
                    + "JOIN physical_book b ON l.physical_book_id = b.physical_book_id "
                    + "JOIN book_info i ON i.book_id = b.book_id "
                    + "JOIN member m ON l.member_number = m.member_number "
                    + "WHERE l.return_date < SYSDATE "
                    + "ORDER BY l.return_date ASC";
		        
		    List<String[]> overdueList = new ArrayList<>();
		    
		    LocalDate today = LocalDate.now(); // 오늘 날짜
		    try (PreparedStatement pstmt = conn.prepareStatement(overdueSql);
		    		
		         ResultSet rs = pstmt.executeQuery()) {
		    	
		    	while (rs.next()) {
		    		// 일반 유저 대출 상태 확인하는것과 똑같은 방식으로 출력
			    	String returnDt = rs.getString("return_dt");
			    	LocalDate dueDate = LocalDate.parse(returnDt);
		            long overdueDays = ChronoUnit.DAYS.between(dueDate, today);
		            // 대신 연체상태인 책정보만 저장하고 나머지는 버림.
		            if (overdueDays > 0) {
			            overdueList.add(new String[] {
			                rs.getString("physical_book_id"),
			                rs.getString("title"),
			                rs.getString("loan_dt"),
			                returnDt, // 반납일자
			                String.valueOf(overdueDays), //연채된 일자.
		                    rs.getString("user_name"),        
		                    rs.getString("user_id"),          
		                    rs.getString("phone")            
			            });
		            }
		        }
		    }

		    if (overdueList.isEmpty()) {
		        System.out.println("현재 연체 중인 도서가 없습니다.");
		        return;
		    }
		    
		    System.out.println("===== 현재 연체 중인 도서 목록 =====");
	        for (int i = 0; i < overdueList.size(); i++) {
	            String[] item = overdueList.get(i);
	            System.out.println("번호 : [ " + (i + 1) + " ] [" + item[0] + "] "
	                    + "연체자: " + item[5] + "(" + item[6] + " / " + item[7] + ") | "
	                    + "연체일수: " + item[4] + "일 | "
	                    + "책 이름: " + item[1]
	                    + " (대출일: " + item[2] + " / 반납예정일: " + item[3] + ")");
	        }
		}

	}

