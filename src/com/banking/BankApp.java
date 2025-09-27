package com.banking;

import java.sql.SQLException;
import java.util.Scanner;

public class BankApp {
	public static void main(String[] args) throws ClassNotFoundException, SQLException {
		while(true) {
			System.out.println("-----------------------------------");
			System.out.println("Welcome to Simple Bank");
			System.out.println("1. Create Account");
			System.out.println("2. Login");
			System.out.println("3. Exit");
			Scanner sc=new Scanner(System.in);
			System.out.println("Enter your Choice: ");
			int choice=sc.nextInt();
			System.out.println("-----------------------------------");
			switch(choice) {
			case 1:
				User.createAccount();
				break;
			case 2:
				User.login();
				break;
			case 3:
				System.out.println("Thanks for using");
				System.exit(0);
			default:
				System.out.println("Invalid Choice");
			}
		}
	}
}

