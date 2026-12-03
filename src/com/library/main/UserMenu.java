package com.library.main;

import java.util.Scanner;

import com.library.account.AccountController;
import com.library.book.BookEdit;
import com.library.loan.LoanController;

public class UserMenu {
	private Scanner scan = new Scanner(System.in);
	private AccountController account = new AccountController();
	private BookEdit bookEdit = new BookEdit();
	private LoanController loanController = new LoanController(); // 유저 대출 컨트롤러

	public void menu()
	{
		System.out.println("=====도서관 프로그램=====");
		System.out.println("현재 위치 : 메인 화면");
		System.out.println("회원 모드 : 일반 회원 모드입니다.");
		System.out.println("1 : 도서 검색");
		System.out.println("2 : 내 대출 상태 확인");
		System.out.println("3 : 도서 대여");
		System.out.println("4 : 도서 반납");
		System.out.println("5 : 로그아웃");
		System.out.println("6 : 회원 탈퇴");

		System.out.print("메뉴선택>> ");
		String choice=scan.nextLine();
		
		switch(choice)
		{
			case "1" :
			{
				System.out.println("\n1 : 도서 검색\n");
				bookEdit.execute("find");
				break;	
			}
			case "2" :
			{
				System.out.println("\n2 : 내 대출 상태 확인\n");
				loanController.execute("myloan");
				break;	
			}
			case "3" :
			{
				System.out.println("\n3 : 도서 대여\n");
				loanController.execute("loan");
				break;	
			}
			case "4" :
			{
				System.out.println("\n4 : 도서 반납\n");
				loanController.execute("book_return");
				break;	
			}
			case "5" :
			{
				System.out.println("\n5 : 로그아웃\n");
				account.execute("logOut");
				break;	
			}
			case "6" :
			{
				System.out.println("\n6 : 회원 탈퇴\n");
				account.execute("deleteAccount");
				break;	
			}
			default :
			{
				System.out.println("\n정해진 메뉴 내에서 선택해야 합니다.\n");

				break;	
			}
		}//switch
		
		return;
	}//menu

}
