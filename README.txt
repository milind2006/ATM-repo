ATM BANKING SYSTEM - JAVA SWING + MYSQL
=======================================

PROJECT CONTENTS
----------------
ATM.java                 Your original uploaded source code (unchanged).
ATMApplication.java      New Swing GUI and application entry point.
ATMRepository.java       Backend/database operations.
DBConnection.java        MySQL JDBC connection settings.
database/atm_db.sql      Database and demo account setup.
run.bat                  Windows compile-and-run helper.

IMPORTANT: KEEPING YOUR ORIGINAL CODE
-------------------------------------
ATM.java is copied exactly as uploaded. It is not modified or replaced.
The complete database-connected application is launched separately using
ATMApplication.java. Your original standalone program can still be run with:
    java ATM

REQUIREMENTS
------------
1. JDK 8 or newer.
2. MySQL Server 8.x (or compatible MySQL server).
3. MySQL Connector/J JDBC driver JAR.

DATABASE SETUP
--------------
1. Start MySQL.
2. Open MySQL Workbench or MySQL command line.
3. Execute database/atm_db.sql.
4. The script creates database atm_db and a demo account:
       Account number: 1001001001
       PIN:            1234
       Opening balance: Rs. 5000.00

JDBC DRIVER
-----------
Download MySQL Connector/J from the official MySQL website:
https://dev.mysql.com/downloads/connector/j/

Place the downloaded JAR in this project folder and rename it:
    mysql-connector-j.jar

Alternatively, keep its original filename and set MYSQL_CONNECTOR to
its full path before running run.bat, for example:
    set MYSQL_CONNECTOR=C:\mysql\mysql-connector-j-9.x.x.jar
    run.bat

RUN ON WINDOWS
--------------
1. Open this project folder in File Explorer.
2. Check DBConnection.java. Default settings are:
       URL:      jdbc:mysql://localhost:3306/atm_db?useSSL=false&serverTimezone=UTC
       Username: root
       Password: (empty)
3. If your MySQL root password is not empty, set it before running:
       set ATM_DB_USER=root
       set ATM_DB_PASSWORD=your_mysql_password
4. Double-click run.bat.

You can also run from CMD in the project directory:
    javac -cp ".;mysql-connector-j.jar" *.java
    java -cp ".;mysql-connector-j.jar" ATMApplication

FEATURES
--------
- Account-number and PIN login.
- Check balance.
- Deposit money.
- Withdraw money with insufficient-balance validation.
- Last 10 transaction records.
- Persistent account balance in MySQL.
- Transaction updates and transaction-history insert are committed together.
- SQL PreparedStatements are used for database operations.

DATABASE TABLES
---------------
accounts:
    account_number, pin_hash, balance, active, created_at

transactions:
    transaction_id, account_number, transaction_type, amount,
    balance_after, created_at

TROUBLESHOOTING
---------------
"Access denied for user":
    Set the correct MySQL username and password.

"No suitable driver":
    MySQL Connector/J JAR is missing from the runtime classpath.

"Unknown database atm_db":
    Execute database/atm_db.sql first.

"Communications link failure":
    Ensure MySQL Server is running and the JDBC URL/port are correct.

NOTE
----
This is an educational/demo ATM project, not production banking software.
For real banking, use stronger PIN hashing (salted password hashing),
role-based access, rate limiting, audit controls, encryption, and secure
deployment practices. Do not use real bank credentials or money.
