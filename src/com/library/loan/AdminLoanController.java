package com.library.loan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

import com.library.account.AccountController;
import com.library.connection.UseDB;

	public class AdminLoanController extends UseDB {
		
		private Scanner s = new Scanner(System.in);// 스캐너
		private Scanner sLine = new Scanner(System.in);// 스캐너
		//private Scanner keywordLineS = new Scanner(System.in);// 스캐너	
		private PhysicalBookDTO PhysicalBookDTO; //실물 책 객채
		//private BookInfoDTO BookInfoDTO; // 도서 종류 객체
		//private List<PhysicalBookDTO> P_Book_List = new ArrayList<>(); // 실물 책 객채 리스트

		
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

		
		// 전체 대출 목록 확인 --------------------------------------------------
		private void view_all_loans_process(Connection conn) throws SQLException {

		    String listSql = "SELECT l.physical_book_id,"
		                   + " TO_CHAR(l.loan_date, 'YYYY-MM-DD') AS loan_dt,"
		                   + " TO_CHAR(l.return_date, 'YYYY-MM-DD') AS return_dt , i.title"
		                   + " FROM book_loan l "
		                   + " JOIN physical_book b ON l.physical_book_id = b.physical_book_id"
		                   + " JOIN book_info i ON i.book_id = b.book_id"
		                   + " ORDER BY l.loan_date";
		        
		    List<String[]> loanedList = new ArrayList<>();

		    try (PreparedStatement pstmt = conn.prepareStatement(listSql);
		         ResultSet rs = pstmt.executeQuery()) {
		        while (rs.next()) {
		            loanedList.add(new String[] {
		                rs.getString("physical_book_id"),
		                rs.getString("title"),
		                rs.getString("loan_dt"),
		                rs.getString("return_dt")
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
		        System.out.println("번호 : [ " + i + " ] [" + item[0] + "] " 
		                + "(대출일: " + item[2] + " / 반납예정일: " + item[3] + ")" + " 책 이름 : "+ item[1]);
		    }
		}
		
		

		// 전체 연체 목록 확인 --------------------------------------------------
		private void view_all_overdue_process(Connection conn) throws SQLException {
			// TRUNC(SYSDATE - l.return_date) SYSDATE의 시간(시,분,초)를 버리고 계산해 정수로 나오게하는 sql문임.
		    String overdueSql = "SELECT l.physical_book_id, "
		                      + " TO_CHAR(l.loan_date, 'YYYY-MM-DD') AS loan_dt, "
		                      + " TO_CHAR(l.return_date, 'YYYY-MM-DD') AS return_dt, "
		                      + " TRUNC(SYSDATE - l.return_date) AS overdue_days , i.title"
		                      + " FROM book_loan l "
		                      + " JOIN physical_book b ON l.physical_book_id = b.physical_book_id " // 실제 테이블명/컬럼명에 맞게 수정
			                  + " JOIN book_info i ON i.book_id = b.book_id"
		                      + " WHERE l.return_date < SYSDATE "
		                      + " ORDER BY l.return_date ASC";
		        
		    List<String[]> overdueList = new ArrayList<>();

		    try (PreparedStatement pstmt = conn.prepareStatement(overdueSql);
		         ResultSet rs = pstmt.executeQuery()) {
		        while (rs.next()) {
		            overdueList.add(new String[] {
		                rs.getString("physical_book_id"),
		                rs.getString("title"),
		                rs.getString("loan_dt"),
		                rs.getString("return_dt"),
		                rs.getString("overdue_days")
		            });
		        }
		    }

		    if (overdueList.isEmpty()) {
		        System.out.println("현재 연체 중인 도서가 없습니다.");
		        return;
		    }
		    
		    System.out.println("===== 현재 연체 중인 도서 목록 =====");
		    for (int i = 0; i < overdueList.size(); i++) {
		        String[] item = overdueList.get(i);
		        System.out.println("번호 : [ " + i + " ] [" + item[0] + "] "
		                + " (대출일: " + item[2] + " / 반납예정일: " + item[3] 
		                + " / 연체일수: " + item[4] + "일)" + " 책 이름 : "+ item[1]);
		    }
		}

	}

