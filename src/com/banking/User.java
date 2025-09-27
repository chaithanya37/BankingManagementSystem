package com.banking;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;


public class User {
	static Scanner sc=new Scanner(System.in);
	static Connection conn=null;
	public static void createAccount() throws ClassNotFoundException, SQLException {
		System.out.println("Enter the Name: ");
		String name=sc.nextLine();
		System.out.println("Enter the email: ");
		String email=sc.nextLine();
		System.out.println("Enter the Mobile Number: ");
		long phone=sc.nextLong();
		sc.nextLine();
		System.out.println("Enter the Password: ");
		String pwd=sc.nextLine();
		System.out.println("Enter the Initial Balance: ");
		double bal=sc.nextDouble();
		int acnum=(int)(Math.random()*100000000);
		String qry="insert into accounts(acnum,name,email,phone,pwd,bal) values(?,?,?,?,?,?)";
		conn=GetConnection.giveConnection();
		PreparedStatement ps=conn.prepareStatement(qry);
		ps.setInt(1, acnum);
		ps.setString(2, name);
		ps.setString(3, email);
		ps.setLong(4, phone);
		ps.setString(5, pwd);
		ps.setDouble(6, bal);
		
		int rs=ps.executeUpdate();
		String sqry="insert into transactions(acnum,description,credit) values(?,?,?)";
		ps=conn.prepareStatement(sqry);
		ps.setInt(1, acnum);
		ps.setString(2, "Initial Balance Deposited");
		ps.setDouble(3, bal);
		ps.executeUpdate();
		System.out.println("Account Created Successfully");
		System.out.println("Account Number: "+acnum);
		
	}
	public static void login() throws SQLException, ClassNotFoundException {
		System.out.println("Enter the Account Number: ");
		int acnum=sc.nextInt();
		sc.nextLine();
		System.out.println("Enter the Password: ");
		String pwd=sc.nextLine();
		String qry="select * from accounts where acnum=? and pwd=?";
		conn=GetConnection.giveConnection();
		PreparedStatement ps=conn.prepareStatement(qry);
		ps.setInt(1, acnum);
		ps.setString(2, pwd);
		
		ResultSet rs=ps.executeQuery();
		if(rs.next()) {
			while(true) {
				System.out.println("------------------------------------------------");
				System.out.println("Welcome "+rs.getString(2));
				System.out.println("1.View Details");
				System.out.println("2.Deposit");
				System.out.println("3.Withdraw");;
				System.out.println("4.Transfer Amount");
				System.out.println("5.Transaction History");
				System.out.println("6.Logout");
				System.out.println("Enter your choice: ");
				int choice=sc.nextInt();
				System.out.println("------------------------------------------------");
				switch(choice) {
				case 1:
					viewDetails(rs);
					break;
				case 2:
					deposit(rs);
					break;
				case 3:
					withdraw(rs);
					break;
				case 4:
					transferAmount(rs);
					break;
				case 5:
					transactionHistory(rs);
					break;
				case 6:
					return;
				default:
					System.out.println("Invalid Option");
				}
			}
		}
		else {
			System.out.println("Invalid Credentials...");
		}
	}
	private static void transactionHistory(ResultSet rs) throws SQLException {
		int acnum=rs.getInt(2);
		String qryString="select * from transactions where acnum=?";
		PreparedStatement ps=conn.prepareStatement(qryString);
		ps.setInt(1, acnum);
		ResultSet res=ps.executeQuery();
		System.out.println("Transaction Id \t Description \t \t \t Credit \t Debit");
		while(res.next()) {
			System.out.println(res.getInt(1)+" \t "+res.getString(3)+" \t \t +"+res.getDouble(4)+" \t -"+res.getDouble(5));
		}
	}
	private static void transferAmount(ResultSet rs) throws SQLException {
		double balance=rs.getDouble(7);
		int acnum=rs.getInt(2);
		System.out.println("Enter the Benificiery Account Number: ");
		int bacnum=sc.nextInt();
		String bqry="select * from accounts where acnum=?";
		PreparedStatement bps=conn.prepareStatement(bqry);
		bps.setInt(1, bacnum);
		ResultSet res=bps.executeQuery();
		if(res.next()) {
			System.out.println("Benificiary Name: "+res.getString(2));
			System.out.println("Benificiary Account Number: "+res.getString(1));
			System.out.println("Enter the amount to transfer: ");
			double amount=sc.nextDouble();
			if(amount<=balance && amount>0) {
				balance-=amount;
				Double bBalance=res.getDouble(7);
				bBalance+=amount;
				String uqry="{ call transfer(?,?)}";
				CallableStatement cs=conn.prepareCall(uqry);
				conn.setAutoCommit(false);
				cs.setDouble(1, balance);
				cs.setInt(2, acnum);
				cs.executeUpdate();
				cs.setDouble(1, bBalance);
				cs.setInt(2, bacnum);
				cs.executeUpdate();
				int utrid=(int)(Math.random()*100000000);
				String qry="insert into transactions(acnum,description,debit,utrid) values(?,?,?,?)";
				PreparedStatement ps=conn.prepareStatement(qry);
				ps.setInt(1, acnum);
				ps.setString(2, "Transfer to "+bacnum);
				ps.setDouble(3, amount);
				ps.setInt(4, utrid);
				ps.executeUpdate();
				qry="insert into transactions(acnum,description,credit,utrid) values(?,?,?,?)";
				ps=conn.prepareStatement(qry);
				ps.setInt(1, bacnum);
				ps.setString(2, "Transfer from "+acnum);
				ps.setDouble(3, amount);
				ps.setInt(4, utrid);
				ps.executeUpdate();
				conn.commit();
				System.out.println("Transfer Successfull");
			}
			else {
				System.out.println("Invalid Amount.....");
			}
		}
		else {
			System.out.println("Invalid Benificiary Account Number.....");
		}
	}
	private static void withdraw(ResultSet rs) throws SQLException {
		double balance=rs.getDouble(7);
		int acnum=rs.getInt(2);
		System.out.println("Enter the amount to withdraw: ");
		double amount=sc.nextDouble();
		if(amount<=balance) {
			balance-=amount;
			String qry="update accounts set bal=? where acnum=?";
			PreparedStatement ps=conn.prepareStatement(qry);
			ps.setDouble(1, balance);
			ps.setInt(2, acnum);
			int res=ps.executeUpdate();
			System.out.println("Withdraw Successful.....");
		}
		else {
			System.out.println("Insufficient Balance.....");
		}
	}
	private static void deposit(ResultSet rs) throws SQLException {
		double balance=rs.getDouble(7);
		int acnum=rs.getInt(2);
		System.out.println("Enter the amount to deposit: ");
		double amount=sc.nextDouble();
		if(amount>0) {
			balance+=amount;
			String qry="update accounts set bal=? where acnum=?";
			PreparedStatement ps=conn.prepareStatement(qry);
			ps.setDouble(1, balance);
			ps.setInt(2, acnum);
			int res=ps.executeUpdate();
			String sqry="insert into transactions(acnum,description,credit) values(?,?,?)";
			ps=conn.prepareStatement(sqry);
			ps.setInt(1, acnum);
			ps.setString(2, "Deposited by self");
			ps.setDouble(3, amount);
			ps.executeUpdate();
			System.out.println("Deposit Successful.....");
		}
		else {
			System.out.println("Invalid Amount.....");
		}
	}
	private static void viewDetails(ResultSet rs) throws SQLException {
		System.out.println("Account Details");
		System.out.println("Account Number: "+rs.getInt(1));
		System.out.println("Name: "+rs.getString(2));
		System.out.println("Email: "+rs.getString(3));
		System.out.println("Mobile Number: "+rs.getLong(4));
		System.out.println("Available Balance: "+rs.getDouble(6));
	}
	
}
