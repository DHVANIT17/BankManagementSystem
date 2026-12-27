drop database if exists bankmanegementsystem;
create database bankmanegementsystem;
use bankmanegementsystem;

create table signup(Form_no int,Name varchar(40),Father_name varchar(40),Gender varchar(8),Date_Of_Birth varchar(20),Email varchar(100),Marital_Status varchar(10),Address varchar(100),City varchar(50),Pincode int,State varchar(50));
create table signup2(Form_no int,Religion varchar(10),Cast varchar(10),Income varchar(20),Education varchar(15),Occupation varchar(15),PAN_No varchar(20),Addhar_No varchar(15),Senior_Citizen varchar(5),Existing_Account varchar(5));
create table signup3(Form_no int,Account_Type varchar(50),Card_No varchar(20),Service_Required varchar(200));
create table login(Form_no int,Card_No varchar(20) PRIMARY KEY,pin varchar(100) NOT NULL,failed_attempts int NOT NULL DEFAULT 0,locked_until bigint NOT NULL DEFAULT 0);
create table bank(card_no varchar(20),date varchar(50),type varchar(20),amount varchar(20));
select * from signup2;
CREATE USER 'bankapp'@'localhost' IDENTIFIED BY '1705';
GRANT SELECT, INSERT, UPDATE ON bankmanegementsystem.* TO 'bankapp'@'localhost';
