package com.library.main;

import java.util.Scanner;

import com.library.account.AccountController;
import com.library.book.BookEdit;
import com.library.loan.AdminLoanController;

public class AdminMenu {
	private Scanner scan = new Scanner(System.in);
	private AccountController account = new AccountController();
	private BookEdit bookEdit = new BookEdit();
	private AdminLoanController AdminloanController = new AdminLoanController();

	public void menu()
	{
		System.out.println("=====도서관 프로그램=====");
		System.out.println("현재 위치 : 메인 화면");
		System.out.println("회원 모드 : 관리자 모드입니다.");
		System.out.println("1 : 도서 검색");
		System.out.println("2 : 도서 추가");
		System.out.println("3 : 도서 삭제");
		System.out.println("4 : 전체 대출 현황 확인");
		System.out.println("5 : 연채 확인");
		System.out.println("6 : 로그아웃");
		System.out.println("7 : 회원 탈퇴");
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
			System.out.println("\n2 : 도서 추가\n");
			bookEdit.execute("insert");
			break;	
		}
		case "3" :
		{
			System.out.println("\n3 : 도서 삭제\n");
			bookEdit.execute("delete");
			break;	
		}
		case "4" :
		{
			System.out.println("\n4 : 전체 대출 현황 확인\n");
			AdminloanController.execute("view_all_loans");
			break;	
		}
		case "5" :
		{
			System.out.println("\n5 : 연채 확인\n");
			AdminloanController.execute("view_overdue_loans");
			break;	
		}
		case "6" :
		{
			System.out.println("\n6 : 로그아웃\n");
			account.execute("logOut");
			break;	
		}
		case "7" :
		{
			System.out.println("\n7 : 회원 탈퇴\n");
			account.execute("deleteAccount");
			break;	
		}
		default :
		{
			return;	
		}
		}//switch
	}//menu
}
