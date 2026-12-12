import os
import sqlite3
import time
import uuid
from datetime import datetime, timedelta

IDENTITY_HASH = "4f5af74bfaaae2db486b808ce2ede232"


def to_epoch_ms(dt: datetime) -> int:
    return int(dt.timestamp() * 1000)


def generate_db(output_path: str) -> None:
    if os.path.exists(output_path):
        os.remove(output_path)

    conn = sqlite3.connect(output_path)
    cur = conn.cursor()

    # Use DELETE journal mode so the backup is a single self-contained .db file
    cur.execute("PRAGMA journal_mode = DELETE;")
    cur.execute("PRAGMA user_version = 4;")
    cur.execute("PRAGMA foreign_keys = ON;")

    cur.execute(
        "CREATE TABLE IF NOT EXISTS `accounts` ("
        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
        "`name` TEXT NOT NULL, "
        "`color` TEXT NOT NULL, "
        "`currency` TEXT NOT NULL, "
        "`initialBalance` REAL NOT NULL, "
        "`isArchived` INTEGER NOT NULL, "
        "`orderIndex` INTEGER NOT NULL, "
        "`createdAt` INTEGER NOT NULL)"
    )
    cur.execute(
        "CREATE TABLE IF NOT EXISTS `transactions` ("
        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
        "`accountId` INTEGER NOT NULL, "
        "`type` TEXT NOT NULL, "
        "`amount` REAL NOT NULL, "
        "`currency` TEXT NOT NULL, "
        "`category` TEXT NOT NULL, "
        "`title` TEXT NOT NULL, "
        "`notes` TEXT NOT NULL, "
        "`date` INTEGER NOT NULL, "
        "`time` INTEGER NOT NULL, "
        "`createdAt` INTEGER NOT NULL, "
        "`updatedAt` INTEGER NOT NULL, "
        "`isArchived` INTEGER NOT NULL, "
        "`transferGroupId` TEXT, "
        "`parentCategory` TEXT, "
        "FOREIGN KEY(`accountId`) REFERENCES `accounts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
    )
    cur.execute(
        "CREATE INDEX IF NOT EXISTS `index_transactions_accountId` ON `transactions` (`accountId`)"
    )
    cur.execute(
        "CREATE TABLE IF NOT EXISTS `templates` ("
        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
        "`name` TEXT NOT NULL, "
        "`type` TEXT NOT NULL, "
        "`amount` REAL, "
        "`category` TEXT, "
        "`note` TEXT, "
        "`accountId` INTEGER, "
        "`createdAt` INTEGER NOT NULL, "
        "`parentCategory` TEXT)"
    )
    cur.execute(
        "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY, identity_hash TEXT)"
    )
    cur.execute(
        "INSERT OR REPLACE INTO room_master_table (id, identity_hash) VALUES(42, ?)",
        (IDENTITY_HASH,),
    )

    now = datetime.now().replace(second=0, microsecond=0)
    created_base = to_epoch_ms(now - timedelta(days=180))

    accounts = [
        (1, "HDFC Bank", "#FF1D4ED8", "₹", 45000.0, 0, 0, created_base),
        (2, "Cash Wallet", "#FF16A34A", "₹", 3500.0, 0, 1, created_base + 1000),
        (3, "ICICI Credit", "#FFDB2777", "₹", 0.0, 0, 2, created_base + 2000),
        (4, "Savings Vault", "#FF0D9488", "₹", 85000.0, 0, 3, created_base + 3000),
    ]
    cur.executemany(
        "INSERT INTO accounts (id, name, color, currency, initialBalance, isArchived, orderIndex, createdAt) "
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
        accounts,
    )

    tx_rows = []

    def add_tx(
        account_id: int,
        tx_type: str,
        amount: float,
        category: str,
        parent_category: str | None,
        notes: str,
        days_ago: int,
        hour: int = 12,
        minute: int = 0,
        title: str | None = None,
        transfer_group_id: str | None = None,
    ) -> None:
        dt = (now - timedelta(days=days_ago)).replace(hour=hour, minute=minute)
        ts = to_epoch_ms(dt)
        tx_rows.append(
            (
                account_id,
                tx_type,
                amount,
                "₹",
                category,
                title or category,
                notes,
                ts,
                ts,
                ts,
                ts,
                0,
                transfer_group_id,
                parent_category,
            )
        )

    def add_transfer(
        from_acc: int,
        from_name: str,
        to_acc: int,
        to_name: str,
        amount: float,
        notes: str,
        days_ago: int,
        hour: int = 15,
    ) -> None:
        gid = str(uuid.uuid4())
        add_tx(
            from_acc,
            "EXPENSE",
            amount,
            "Transfer",
            None,
            notes,
            days_ago,
            hour,
            10,
            title=f"Transfer to {to_name}",
            transfer_group_id=gid,
        )
        add_tx(
            to_acc,
            "INCOME",
            amount,
            "Transfer",
            None,
            notes,
            days_ago,
            hour,
            10,
            title=f"Transfer from {from_name}",
            transfer_group_id=gid,
        )

    # Monthly salary & recurring rent/SIPs across 6 months (150, 120, 90, 60, 30, 5 days ago)
    for m_idx, days in enumerate([155, 125, 95, 65, 35, 5]):
        add_tx(1, "INCOME", 78000.0, "Main Job", "Salary", "Monthly salary credit", days, 9, 30)
        add_tx(1, "EXPENSE", 18500.0, "Rent", "Housing", "Monthly apartment rent", days - 1, 10, 0)
        add_tx(1, "EXPENSE", 5000.0, "Mutual Funds", "Investments", "Nifty 50 Index SIP", days - 2, 11, 15)
        add_tx(1, "EXPENSE", 999.0, "Internet", "Communication, PC", "Fiber broadband bill", days - 3, 14, 0)
        if m_idx % 2 == 0:
            add_tx(1, "INCOME", 14500.0, "Freelance", "Salary", "UI consulting milestone", days - 8, 17, 45)
        add_transfer(1, "HDFC Bank", 4, "Savings Vault", 15000.0, "Monthly savings sweep", days - 4, 16)

    # Recent 30-day & 7-day activity for rich Testing (today = 0 days ago)
    add_tx(1, "EXPENSE", 240.0, "Bar, cafe", "Food", "Morning coffee at Blue Tokai", 0, 9, 15)
    add_tx(2, "EXPENSE", 160.0, "Vegetables", "Groceries", "Fresh tomatoes and greens", 0, 11, 30)
    add_tx(3, "EXPENSE", 850.0, "Restaurant", "Food", "Swiggy dinner with friends", 0, 20, 10)

    add_tx(2, "EXPENSE", 180.0, "Bar, cafe", "Food", "Morning coffee at Blue Tokai", 1, 8, 50)
    add_tx(1, "EXPENSE", 2150.0, "Electricity", "Housing", "BESCOM monthly bill", 1, 13, 20)
    add_tx(3, "EXPENSE", 3299.0, "Clothing", "Shopping", "Winter jacket", 2, 18, 40)
    add_tx(2, "EXPENSE", 500.0, "Train", "Transportation", "Metro card recharge", 2, 10, 5)

    # Duplicate-name subcategories to showcase parentCategory disambiguation
    add_tx(1, "EXPENSE", 4200.0, "Maintenance", "Vehicle", "Annual car servicing & oil change", 3, 14, 0)
    add_tx(1, "EXPENSE", 1500.0, "Maintenance", "Housing", "Apartment society maintenance", 4, 11, 0)
    add_tx(1, "EXPENSE", 6500.0, "Insurance", "Health", "Annual family health insurance", 6, 12, 30)
    add_tx(3, "EXPENSE", 4800.0, "Insurance", "Vehicle", "Comprehensive car insurance", 9, 15, 45)

    add_tx(1, "EXPENSE", 1200.0, "Fuel", "Transportation", "Petrol full tank", 4, 19, 15)
    add_tx(3, "EXPENSE", 649.0, "Streaming", "Life & Entertainment", "Netflix & Spotify bundle", 6, 9, 0)
    add_tx(2, "EXPENSE", 95.0, "Milk", "Groceries", "Daily milk & curd", 7, 7, 30)
    add_tx(3, "EXPENSE", 1450.0, "Movie", "Life & Entertainment", "IMAX tickets and popcorn", 8, 21, 0)
    add_tx(1, "EXPENSE", 1800.0, "Gym", "Life & Entertainment", "Monthly gym membership", 10, 8, 0)
    add_tx(2, "EXPENSE", 320.0, "Cab", "Transportation", "Airport cab", 11, 6, 45)
    add_tx(3, "EXPENSE", 1120.0, "Medicine", "Health", "Pharmacy refill", 13, 17, 20)
    add_tx(1, "EXPENSE", 280.0, "Bar, cafe", "Food", "Morning coffee at Blue Tokai", 14, 10, 0)
    add_tx(2, "EXPENSE", 500.0, "Train", "Transportation", "Metro card recharge", 16, 9, 25)
    add_tx(3, "EXPENSE", 790.0, "Restaurant", "Food", "Swiggy dinner", 18, 20, 45)
    add_tx(1, "EXPENSE", 8900.0, "Electronics", "Shopping", "Mechanical keyboard", 22, 16, 10)
    add_tx(1, "EXPENSE", 2400.0, "Books", "Education", "Technical books order", 26, 14, 30)
    add_tx(1, "EXPENSE", 1500.0, "Donation", "Charity", "Local shelter donation", 42, 11, 20)
    add_tx(4, "INCOME", 1250.0, "Stocks", "Investments", "Quarterly dividend", 20, 10, 0)
    add_transfer(1, "HDFC Bank", 2, "Cash Wallet", 3000.0, "ATM cash withdrawal", 12, 13)
    add_transfer(1, "HDFC Bank", 3, "ICICI Credit", 8500.0, "Credit card bill payment", 7, 11)

    cur.executemany(
        "INSERT INTO transactions ("
        "accountId, type, amount, currency, category, title, notes, date, time, "
        "createdAt, updatedAt, isArchived, transferGroupId, parentCategory"
        ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
        tx_rows,
    )

    now_ms = to_epoch_ms(now)
    templates = [
        ("Morning Coffee", "EXPENSE", 180.0, "Bar, cafe", "Morning coffee at Blue Tokai", 1, now_ms - 4000, "Food"),
        ("Monthly Rent", "EXPENSE", 18500.0, "Rent", "Monthly apartment rent", 1, now_ms - 3000, "Housing"),
        ("Metro Top-up", "EXPENSE", 500.0, "Train", "Metro card recharge", 2, now_ms - 2000, "Transportation"),
        ("Freelance Payout", "INCOME", 15000.0, "Freelance", "Client milestone", 1, now_ms - 1000, "Salary"),
    ]
    cur.executemany(
        "INSERT INTO templates (name, type, amount, category, note, accountId, createdAt, parentCategory) "
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
        templates,
    )

    conn.commit()
    conn.close()


if __name__ == "__main__":
    out_file = os.path.join(os.path.dirname(__file__), "pocket_wallet_sample.db")
    generate_db(out_file)
    print(f"Generated {out_file}")
