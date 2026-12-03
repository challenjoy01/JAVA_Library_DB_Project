package com.library.book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;

import java.util.Scanner;
import java.util.ArrayList;

import com.library.connection.UseDB;

public class BookEdit extends UseDB {	
	@Override
	protected void doExecute(Connection conn, String job) {
		switch (job) {
			case "insert":
				bookInsert(conn);
				break;
				
			case "delete":
				bookDelete(conn);
				break;
				
			case "find":
				bookFind(conn);
				break;
				
			default:
				System.out.println("\n정해진 메뉴 내에서 선택해야 합니다.\n");
		}
	}
	
	private void bookInsert(Connection conn) {
		Scanner scan = new Scanner(System.in);
		
		System.out.println("=====도서 추가=====");
		System.out.println("(q를 입력해 도중에 취소할 수 있습니다)");
		
		// ISBN 입력받기
		String isbn = null;
		
		while (true) {
			System.out.println("\n도서 ID(ISBN, 13자리 숫자)를 입력하세요.");
			System.out.print(">> ");
			
			isbn = scan.nextLine();
			
			if (isbn.equalsIgnoreCase("q")) {
				System.out.println("도서 추가가 취소되었습니다.\n");
				return;
			}
			
			if (isbn.matches("[0-9]{13}")) {
			    break;
			} else {
			    System.out.println("error: ISBN은 13자리 숫자로 입력해야 합니다.");
			}
		}
		
		// 이미 등록되어 있는 도서인지 확인
		String sqlBookInfo = "SELECT title, author FROM book_info WHERE book_id = ?";

		try (PreparedStatement pstmt = conn.prepareStatement(sqlBookInfo)) {
		    pstmt.setString(1, isbn);

		    try (ResultSet rs = pstmt.executeQuery()) {
		        if (rs.next()) {
		            String rTitle = rs.getString("title");
		            String rAuthor = rs.getString("author");

		            System.out.println("\n도서명: " + rTitle);
		            System.out.println("저자: " + rAuthor);
		            
		            System.out.println("\n이미 등록되어 있는 도서입니다. 실물 도서를 추가하시겠습니까? [y/N]");
		            System.out.print(">> ");
		            
		            String addBook = scan.nextLine();
					
		            if (addBook.equalsIgnoreCase("y")) {
		            	// 실물 도서 insert
						//
						//
						//
						//
		            	System.out.println("실물 도서가 추가되었습니다.\n");
		            } else {
		            	System.out.println("도서 추가가 취소되었습니다.\n");
		            }
		            
		            return;
		        }
		    }
		} catch (SQLException e) {
		    e.printStackTrace();
		    return;
		}
		
		// 도서 제목 입력받기
		String title = null;

		while (true) {
		    System.out.println("\n도서 제목을 입력하세요.");
		    System.out.print(">> ");

		    title = scan.nextLine();

		    if (title.equals("q")) {
		    	System.out.println("도서 추가가 취소되었습니다.\n");
		        return;
		    }
		    
		    if (!title.trim().isEmpty()) {
		    	break;
		    } else {
		    	System.out.println("error: 도서 제목은 필수 입력 항목입니다.");
		    }
		}
		
		// 저자 입력받기
		String author = null;

		while (true) {
		    System.out.println("\n저자를 입력하세요.");
		    System.out.print(">> ");

		    author = scan.nextLine();

		    if (author.equalsIgnoreCase("q")) {
		    	System.out.println("도서 추가가 취소되었습니다.\n");
		        return;
		    }
		    
		    if (!author.trim().isEmpty()) {
		    	break;
		    } else {
		    	System.out.println("error: 저자는 필수 입력 항목입니다.");
		    }
		}
		
		// 출판사 입력받기
		System.out.println("\n출판사를 입력하세요.");
		System.out.print(">> ");

		String publisher = scan.nextLine();

		if (publisher.equalsIgnoreCase("q")) {
		    return;
		}
		
		// 분류 코드 입력받기
		String categoryCode = null;

		while (true) {
		    System.out.println("\n분류 코드(3자리 숫자)를 입력하세요.");
		    System.out.print(">> ");

		    categoryCode = scan.nextLine();

		    if (categoryCode.equalsIgnoreCase("q")) {
		    	System.out.println("도서 추가가 취소되었습니다.\n");
		        return;
		    }

		    if (!categoryCode.matches("[0-9]{3}")) {
		        System.out.println("error: 분류 코드는 3자리 숫자로 입력해야 합니다.");
		    } else {
		        String sqlCategoryCode = "SELECT category_code FROM book_category WHERE category_code = ?";

		        try (PreparedStatement pstmt = conn.prepareStatement(sqlCategoryCode)) {
		            pstmt.setString(1, categoryCode);

		            try (ResultSet rs = pstmt.executeQuery()) {
		                if (rs.next()) {
		                    break;
		                }
		                else {
		                    System.out.println("error: 존재하지 않는 분류 코드입니다.");
		                }
		            }
		        } catch (SQLException e) {
		            e.printStackTrace();
		            return;
		        }
		    }
		}
		
		// 권차 입력받기
		int seriesInfo = -1;

		while (true) {
		    System.out.println("\n권차를 입력하세요. (단행본은 0)");
		    System.out.print(">> ");

		    String input = scan.nextLine();

		    if (input.equalsIgnoreCase("q")) {
		    	System.out.println("도서 추가가 취소되었습니다.\n");
		        return;
		    }

		    try {
		        seriesInfo = Integer.parseInt(input);

		        if (seriesInfo >= 0) {
		            break;
		        } else {
		            System.out.println("error: 권차는 0 이상의 숫자로 입력해야 합니다.");
		        }

		    } catch (NumberFormatException e) {
		        System.out.println("error: 권차는 숫자로 입력해야 합니다.");
		    }
		}
		
		System.out.println("\n-----추가하려는 도서 정보-----");
		System.out.println("도서 ID(ISBN) : " + isbn);
		System.out.println("책 이름 : " + title);
		System.out.println("저자 : " + author);
		System.out.println("출판사 : " + publisher);
		System.out.println("분류 코드 : " + categoryCode);
		System.out.println("권차 : " + seriesInfo);
		
		System.out.println("도서 정보를 추가하시겠습니까? [y/N]");
	    System.out.print(">> ");
	    
	    String insertBook = scan.nextLine();
	    
	    if (!insertBook.equalsIgnoreCase("y")) {
	    	System.out.println("도서 추가가 취소되었습니다.\n");
	    	return;
	    }
	    
	    // 새 도서 insert
		//
		//
		//
		//
	}
	

	// 잘 작동하는지 아직 확인 필요
	public void bookDelete(Connection conn) {
		Scanner scan = new Scanner(System.in);

		System.out.println("=====도서 삭제=====");
		System.out.println("(q를 입력해 도중에 취소할 수 있습니다)\n");
		
		String isbn = null;
		
		while (true) {
	        System.out.println("삭제할 도서의 ISBN을 입력하세요.");
	        System.out.print(">> ");

	        isbn = scan.nextLine();

	        if (isbn.equalsIgnoreCase("q")) {
	            System.out.println("도서 삭제가 취소되었습니다.\n");
	            return;
	        }

	        if (isbn.matches("[0-9]{13}")) {
	            break;
	        }

	        System.out.println("error: ISBN은 13자리 숫자로 입력해야 합니다.\n");
	    }
		
		String sql = "SELECT title, author FROM book_info WHERE book_id = ?";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
		    pstmt.setString(1, isbn);

		    try (ResultSet rs = pstmt.executeQuery()) {
		        if (rs.next()) {
		            System.out.println("\n도서명: " + rs.getString("title"));
		            System.out.println("저자: " + rs.getString("author"));
		        } else {
		            System.out.println("error: 등록되지 않은 ISBN입니다.\n");
		            return;
		        }
		    }
		} catch (SQLException e) {
		    e.printStackTrace();
		    return;
		}
		
		
		/* 대출 기록 확인하는 임시 코드
		String sqlLoan1 =
			    "SELECT p.physical_book_id, p.call_number, " +
			    "       l.member_number, l.loan_date, l.return_date " +
			    "FROM physical_book p " +
			    "JOIN book_loan l ON p.physical_book_id = l.physical_book_id " +
			    "WHERE p.book_id = ?";
		
		try (PreparedStatement pstmt = conn.prepareStatement(sqlLoan1)) {
			pstmt.setString(1, isbn);
			
			try (ResultSet rs = pstmt.executeQuery()) {
			    boolean hasLoan = false;
	
			    while (rs.next()) {
			        hasLoan = true;
	
			        System.out.println("실물 도서 ID: " + rs.getString("physical_book_id"));
			        System.out.println("청구기호: " + rs.getString("call_number"));
			        System.out.println("대출 회원 번호: " + rs.getInt("member_number"));
			        System.out.println("대출일: " + rs.getDate("loan_date"));
			        System.out.println("반납 예정일: " + rs.getDate("return_date"));
			        System.out.println("--------------------");
			    }
			}
		} catch (SQLException e) {
		    e.printStackTrace();
		    return;
		}
		*/
		
		while (true) {
			System.out.println("\n삭제 방식을 선택하세요.");
			System.out.println("1. 도서 정보 삭제");
			System.out.println("2. 실물 도서 삭제");
			System.out.print("메뉴 선택>> ");
	
			String choice = scan.nextLine();
			
			System.out.println();
			
			if (choice.equalsIgnoreCase("q")) {
				System.out.println("도서 삭제가 취소되었습니다.\n");
		        return;
			}
			
			switch (choice) {
			    case "1":
			    	String sqlLoan = "SELECT COUNT(*) " +
			    					 "FROM physical_book p " +
			    					 "JOIN book_loan l ON p.physical_book_id = l.physical_book_id " +
			    					 "WHERE p.book_id = ?";

				    try (PreparedStatement pstmt = conn.prepareStatement(sqlLoan)) {
				        pstmt.setString(1, isbn);
	
				        try (ResultSet rs = pstmt.executeQuery()) {
				            rs.next();
	
				            if (rs.getInt(1) > 0) {
				            	// 도서가 대출 중인 상태일 때
				                System.out.println("warning: 대출 상태인 실물 도서가 있어 삭제할 수 없습니다.");
				                System.out.println("무시하고 삭제하시겠습니까? (대출 기록까지 삭제됩니다.) [y/N]");
				                System.out.print(">> ");
				                
				                String ignoreDelete = scan.nextLine();
				                
				                if (!ignoreDelete.equalsIgnoreCase("y")) {
				                	System.out.println("도서 삭제가 취소되었습니다.\n");
				                	return;
				                }
				            } else {
				            	// 도서가 대출 중인 상태가 아닐 때
				                System.out.println("정말 삭제하시겠습니까? [y/N]");
				                System.out.print(">> ");
				                
				                String realDelete = scan.nextLine();
				                
				                if (!realDelete.equalsIgnoreCase("y")) {
				                	System.out.println("도서 삭제가 취소되었습니다.\n");
				                	return;
				                }
				            }
				            
				            // 해당 도서의 대출 기록 삭제
				            String deleteLoan = "DELETE FROM book_loan " +
				            	    			"WHERE physical_book_id IN (" +
				            	    			"    SELECT physical_book_id " +
				            	    			"    FROM physical_book " +
				            	    			"    WHERE book_id = ?" +
				            	    			")";
				            
			            	try (PreparedStatement deletePstmt = conn.prepareStatement(deleteLoan)) {
			            		deletePstmt.setString(1, isbn);
			            		
			            	    int deletedCount = deletePstmt.executeUpdate();

			            	    System.out.println("대출 기록 " + deletedCount + "건을 삭제하였습니다.");
			            	} catch (SQLException e) {
			            	    e.printStackTrace();
			            	    return;
			            	}
			            	
			            	String checkSql =
			            		    "SELECT COUNT(*) FROM physical_book WHERE book_id = ?";

			            		try (PreparedStatement checkPstmt = conn.prepareStatement(checkSql)) {
			            		    checkPstmt.setString(1, isbn);

			            		    try (ResultSet rs1 = checkPstmt.executeQuery()) {
			            		        rs1.next();
			            		        System.out.println("Java DB에서 조회한 실물 도서 수: " + rs1.getInt(1));
			            		    }
			            		}
			            		
			            		System.out.println("접속 URL: " +
			            			    conn.getMetaData().getURL());

			            			System.out.println("접속 사용자: " +
			            			    conn.getMetaData().getUserName());

			            			try (PreparedStatement pstmt1 = conn.prepareStatement(
			            			        "SELECT SYS_CONTEXT('USERENV', 'CON_NAME'), " +
			            			        "SYS_CONTEXT('USERENV', 'CURRENT_SCHEMA') FROM dual")) {

			            			    try (ResultSet rs1 = pstmt1.executeQuery()) {
			            			        rs1.next();
			            			        System.out.println("컨테이너: " + rs1.getString(1));
			            			        System.out.println("스키마: " + rs1.getString(2));
			            			    }
			            			}
			            	
			            	// 해당 도서의 실물 도서 삭제			            	
			            	String deletePhysical = "DELETE FROM physical_book WHERE book_id = ?";
			            	
		            		try (PreparedStatement physicalPstmt = conn.prepareStatement(deletePhysical)) {
		            		    physicalPstmt.setString(1, isbn);

		            		    int deletedCount = physicalPstmt.executeUpdate();
		            		    
		            		    System.out.println("삭제 ISBN: [" + isbn + "]");
		            		    System.out.println("실물 도서 " + deletedCount + "권을 삭제하였습니다.");
		            		} catch (SQLException e) {
		            		    e.printStackTrace();
		            		    return;
		            		}
		            		
		            		// 해당 도서의 정보 삭제
		            		String deleteBook = "DELETE FROM book_info WHERE book_id = ?";

	            			try (PreparedStatement bookPstmt = conn.prepareStatement(deleteBook)) {
	            			    bookPstmt.setString(1, isbn);
	            			    
	            			    int deletedCount = bookPstmt.executeUpdate();

	            			    System.out.println("도서 정보 " + deletedCount + "건을 삭제하였습니다.");
	            			} catch (SQLException e) {
	            			    e.printStackTrace();
	            			    return;
	            			}
				        }
				    } catch (SQLException e) {
				        e.printStackTrace();
				    }
				    
				    return;
	
			    case "2":
			        // 실물 도서 삭제
			    	break;
	
			    default:
			        System.out.println("error: 올바른 메뉴를 선택해 주세요.");
			        break;
			}
		}
	}
	
	public void bookFind(Connection conn) {
		// 등록된 도서가 있는지 확인, 없으면 검색 취소
		String sqlCount = "SELECT COUNT(*) FROM book_info";

		try (PreparedStatement pstmt = conn.prepareStatement(sqlCount);
		     ResultSet rs = pstmt.executeQuery()) {

		    rs.next();

		    if (rs.getInt(1) == 0) {
		        System.out.println("error: 등록된 도서가 없습니다.\n");
		        return;
		    }

		} catch (SQLException e) {
		    e.printStackTrace();
		    return;
		}
		
		Scanner scan = new Scanner(System.in);

		System.out.println("=====도서 검색=====");
		System.out.println("(q를 입력해 도중에 취소할 수 있습니다)");
		
		while (true) {
			ArrayList<BookInfo> bookList = new ArrayList<>();
			
			System.out.println("\n검색할 도서명을 입력하세요.");
			System.out.print(">> ");
	
			String title = scan.nextLine();
			
			System.out.println();
			
			if (title.equalsIgnoreCase("q")) {
			    System.out.println("도서 검색이 취소되었습니다.\n");
			    return;
			}
			
			if (title.trim().isEmpty()) {
			    System.out.println("error: 도서명을 입력해 주세요.");
			} else {
				String sqlBook = "SELECT b.*, " +
							     "       COUNT(p.physical_book_id) AS total_count, " +
							     "       COUNT(p.physical_book_id) - " +
							     "       COUNT(l.physical_book_id) AS available_count " +
							     "FROM book_info b " +
							     "LEFT JOIN physical_book p ON b.book_id = p.book_id " +
							     "LEFT JOIN book_loan l ON p.physical_book_id = l.physical_book_id " +
							     "WHERE b.title LIKE ? " +
							     "GROUP BY b.book_id, b.title, b.author, b.publisher, " +
							     "         b.category_code, b.series_info";
				
				try (PreparedStatement pstmt = conn.prepareStatement(sqlBook)) {
				    pstmt.setString(1, "%" + title + "%");
				    
				    try (ResultSet rs = pstmt.executeQuery()) {
				        while (rs.next()) {
				        	BookInfo book = new BookInfo(
			        			rs.getString("book_id"),
			        			rs.getString("title"),
			        			rs.getString("author"),
			        			rs.getString("publisher"),
			        			rs.getInt("series_info"),
			        			rs.getInt("total_count"),
			        			rs.getInt("available_count")
			        		);
			        		bookList.add(book);
				        }
				    }
				} catch (SQLException e) {
					e.printStackTrace();
				}
				
				if (bookList.isEmpty()) {
				    System.out.println("검색 결과가 없습니다.");
				    continue;
				}
				
				// 검색 결과 오름차순 정리
				bookList.sort((b1, b2) -> b1.getIsbn().compareTo(b2.getIsbn()));
				
				// 검색 결과 출력
				for (int i = 0; i < bookList.size(); i++) {
				    BookInfo book = bookList.get(i);

				    System.out.println(
				        (i + 1) + ". " +
				        book.getTitle() + " / " +
				        book.getAuthor() + " / " +
				        book.getPublisher()
				    );
				    
				    System.out.println(
			    		"   ㄴ대출 가능: " + book.getAvailableCount() + "권"
			    	);
				}
				
				System.out.println();
				return;
			}
			
			System.out.println();
		}
	}
}
