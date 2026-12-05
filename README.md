# CSCE 310 Online Bookstore

## Setup

```bash
brew install mysql
brew tap mongodb/brew
brew trust mongodb/brew
brew install mongodb-community mongodb-database-tools mongosh
brew services start mysql
brew services start mongodb-community

pip3 install flask requests pymongo mysql-connector-python

mkdir -p server/lib
curl -L -o server/lib/mysql-connector-j-9.1.0.jar https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/9.1.0/mysql-connector-j-9.1.0.jar
curl -L -o server/lib/jbcrypt-0.4.jar https://repo1.maven.org/maven2/org/mindrot/jbcrypt/0.4/jbcrypt-0.4.jar

xattr -dr com.apple.quarantine client/lib/javafx-sdk
```

## Database

```bash
mysql -u root < scripts/create_mysql_db.sql
mysql -u root < scripts/populate_mysql_db.sql
mongosh --quiet scripts/create_mongo_db.js
mongosh --quiet scripts/populate_mongo_db.js
```

To reset:

```bash
mysql -u root -e "DROP DATABASE IF EXISTS users_db; DROP DATABASE IF EXISTS orders_db;"
```

Then rerun the four database commands.

## Build

```bash
javac -cp "server/lib/*" server/user_service.java
javac --module-path client/lib/javafx-sdk/lib --add-modules javafx.controls -d client/out $(find client -name "*.java")
```

## Run

Each in its own terminal:

```bash
java -cp "server/lib/*:server" user_service
python3 server/book_service.py
python3 server/order_service.py
java --module-path client/lib/javafx-sdk/lib --add-modules javafx.controls -cp client/out customer.CustomerApp
java --module-path client/lib/javafx-sdk/lib --add-modules javafx.controls -cp client/out manager.ManagerApp
```

To email bills, start the order service with a Gmail app password:

```bash
SMTP_USER=you@gmail.com SMTP_PASSWORD=yourapppassword python3 server/order_service.py
```

## Test accounts

| Username | Password | Role |
|---|---|---|
| alice | alice123 | customer |
| bob | bob123 | customer |
| carol | carol123 | customer |
| admin | admin123 | manager |