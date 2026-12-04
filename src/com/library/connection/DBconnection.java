package com.library.connection;
import com.library.config.ConfigData;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


/**
 * DB에 접속하기 위한 Connection 객체를 반환하는 메서드와,
 * 실물 도서의 청구기호를 만들어 주는 메서드를 작성한 클래스.
 * 
 * getConnection(), makeCallNumber()는 static로 선언되어 객체 생성 없이 사용 가능합니다.
 */
public class DBconnection {
	/**
	 * DB에 접속하기 위한 Connection 객체를 반환하는 메서드.
	 */
	public static Connection getConnection() throws SQLException {
		ConfigData configData  = new ConfigData();
		String url ="jdbc:oracle:thin:@localhost:1521/xe";
		Connection conn =DriverManager.getConnection(url, 
											configData.getId(), 
											configData.getPw());
		conn.setAutoCommit(false);//자동 커밋 off - commit를 개발자가 직접 호출
		// 자동 커밋이면 rollback이 불가합니다.
		
		return conn;
	}
	
	
	/**
	 * 실물 도서에 붙일 청구기호를 만들어 반환하는 메서드.
	 * 
	 * 청구기호 형식 : 분류코드 + " " + 저자 첫1자 + ISBN 마지막3자 + 제목 첫1자
	 * 				 + " " + 권차기호(단행본이면 생략) + " " + 복본기호
	 * 예) 단행본 : "800 한595채 c.1"
	 *     시리즈 1권의 두 번째 사본 : "800 조620해 v.1 c.2"
	 * 
	 * 복본기호의 번호는 "DB에 이미 등록된 같은 ISBN의 실물 도서 수 + 1" 입니다.
	 * 따라서 physical_book에 새 실물 도서를 INSERT 하기 "전에" 호출해야 합니다.
	 * (INSERT 한 뒤에 호출하면 번호가 하나 더 커집니다.)
	 * 
	 * 사용 예)
	 * String callNumber = DBconnection.makeCallNumber(conn, categoryCode, author, isbn, title, seriesInfo);
	 * // callNumber를 physical_book.call_number에 INSERT
	 * 
	 * @param conn DB에 접속하기 위한 도구 (복본 번호를 알아내기 위해 필요)
	 * @param categoryCode 분류 코드 (3자리 숫자 문자열)
	 * @param author 저자 (필수)
	 * @param isbn ISBN (13자리 숫자 문자열)
	 * @param title 제목 (필수)
	 * @param seriesInfo 권차 (단행본이면 0, 시리즈면 몇 권째인지)
	 * @return 청구기호 문자열
	 * @throws IllegalArgumentException 청구기호를 만들 수 없는 값이 들어온 경우
	 * @throws SQLException DB 조회 중 오류가 난 경우
	 */
	public static String makeCallNumber(Connection conn, String categoryCode, String author,
										String isbn, String title, int seriesInfo) throws SQLException {
		// 청구기호를 만들 수 있는 값인지 확인
		if (categoryCode == null || !categoryCode.matches("[0-9]{3}")) {
			throw new IllegalArgumentException("분류 코드는 3자리 숫자여야 합니다: " + categoryCode);
		}
		if (isbn == null || !isbn.matches("[0-9]{13}")) {
			throw new IllegalArgumentException("ISBN은 13자리 숫자여야 합니다: " + isbn);
		}
		if (author == null || author.trim().isEmpty()) {
			throw new IllegalArgumentException("저자는 반드시 입력해야 합니다.");
		}
		if (title == null || title.trim().isEmpty()) {
			throw new IllegalArgumentException("제목은 반드시 입력해야 합니다.");
		}
		if (seriesInfo < 0) {
			throw new IllegalArgumentException("권차는 0 이상의 숫자여야 합니다: " + seriesInfo);
		}
		
		// 저자 첫 1자 (앞뒤 공백은 제외하고 첫 글자)
		String authorFirst = author.trim().substring(0, 1);
		
		// ISBN 마지막 3자 (13자리 중 10번 인덱스부터 끝까지)
		String isbnLast3 = isbn.substring(10);
		
		// 제목 첫 1자
		String titleFirst = title.trim().substring(0, 1);
		
		// 권차기호 : 단행본(0)이면 생략, 시리즈면 "v.권차"
		String volumeMark;
		if (seriesInfo == 0) {
			volumeMark = "";
		} else {
			volumeMark = "v." + seriesInfo;
		}
		
		// 복본기호 : 이 도서관에 같은 책이 이미 몇 권 있는지 DB에서 센 뒤 +1 (이번에 들어올 책이 몇 번째인지)
		String copyMark = "c." + (countPhysicalBooks(conn, isbn) + 1);
		
		// 청구기호 조립 : 권차기호가 없으면 그 자리의 공백도 같이 생략
		String callNumber = categoryCode + " " + authorFirst + isbnLast3 + titleFirst + " ";
		if (!volumeMark.isEmpty()) {
			callNumber += volumeMark + " ";
		}
		callNumber += copyMark;
		
		return callNumber;
	}
	
	
	/**
	 * 이미 book_info에 등록된 도서의 청구기호를 만들어 반환하는 메서드.
	 * 
	 * "이미 등록된 ISBN에 실물 도서만 추가"하는 경우에 사용합니다.
	 * book_info에서 분류 코드, 저자, 제목, 권차를 가져와 
	 * makeCallNumber(conn, categoryCode, author, isbn, title, seriesInfo)로 만듭니다.
	 * 마찬가지로 physical_book에 INSERT 하기 "전에" 호출해야 합니다.
	 * 
	 * @param conn DB에 접속하기 위한 도구
	 * @param isbn 이미 등록된 도서의 ISBN
	 * @return 청구기호 문자열. book_info에 해당 ISBN이 없으면 null
	 * @throws SQLException DB 조회 중 오류가 난 경우
	 */
	public static String makeCallNumber(Connection conn, String isbn) throws SQLException {
		String sql = "SELECT category_code, author, title, series_info FROM book_info WHERE book_id = ?";
		
		String categoryCode;
		String author;
		String title;
		int seriesInfo;
		
		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, isbn);
			
			try (ResultSet rs = pstmt.executeQuery()) {
				if (!rs.next()) {
					return null;	// 등록되지 않은 ISBN
				}
				categoryCode = rs.getString("category_code");
				author = rs.getString("author");
				title = rs.getString("title");
				seriesInfo = rs.getInt("series_info");
			}
		}
		
		return makeCallNumber(conn, categoryCode, author, isbn, title, seriesInfo);
	}
	
	
	/**
	 * physical_book에 같은 ISBN의 실물 도서가 몇 권 등록되어 있는지 세는 메서드.
	 * 
	 * @param conn DB에 접속하기 위한 도구
	 * @param isbn 도서 ID(ISBN)
	 * @return 등록된 실물 도서 수 (없으면 0)
	 */
	private static int countPhysicalBooks(Connection conn, String isbn) throws SQLException {
		String sql = "SELECT COUNT(*) FROM physical_book WHERE book_id = ?";
		
		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, isbn);
			
			try (ResultSet rs = pstmt.executeQuery()) {
				rs.next();
				return rs.getInt(1);
			}
		}
	}
}