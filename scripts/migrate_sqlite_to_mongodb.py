#!/usr/bin/env python3
"""Import the legacy ICS SQLite database into the MongoDB collections used by Spring Boot.

Usage:
  pip install -r requirements-migration.txt
  $env:MONGODB_URI = "mongodb+srv://..."
  $env:MONGODB_DATABASE = "ics"
  python scripts/migrate_sqlite_to_mongodb.py "C:\\path\\to\\old\\ics.db"

By default the script refuses to import if any target collection already contains data.
Pass --replace only when you intentionally want to clear those collections first.
"""

from __future__ import annotations

import argparse
import os
import sqlite3
import sys
from datetime import datetime, timezone
from pathlib import Path

from pymongo import MongoClient

COLLECTIONS = ("categories", "suppliers", "products", "stockTransactions", "counters")


def read_rows(connection: sqlite3.Connection, query: str) -> list[sqlite3.Row]:
    return connection.execute(query).fetchall()


def parse_sqlite_datetime(value: str | None) -> datetime:
    if not value:
        return datetime.now(timezone.utc)
    parsed = datetime.fromisoformat(value.replace("Z", "+00:00"))
    # SQLite CURRENT_TIMESTAMP values in the legacy application are UTC strings without an offset.
    if parsed.tzinfo is None:
        parsed = parsed.replace(tzinfo=timezone.utc)
    return parsed.astimezone(timezone.utc)


def main() -> int:
    parser = argparse.ArgumentParser(description="Migrate legacy ICS SQLite records to MongoDB Atlas.")
    parser.add_argument("sqlite_file", type=Path, help="Path to the legacy ics.db file")
    parser.add_argument("--replace", action="store_true", help="Drop target collections before importing")
    args = parser.parse_args()

    uri = os.environ.get("MONGODB_URI")
    database_name = os.environ.get("MONGODB_DATABASE", "ics")
    if not uri:
        parser.error("Set the MONGODB_URI environment variable before running this script.")
    if not args.sqlite_file.is_file():
        parser.error(f"SQLite database file not found: {args.sqlite_file}")

    with sqlite3.connect(args.sqlite_file) as connection:
        connection.row_factory = sqlite3.Row
        categories = [dict(row) for row in read_rows(connection, "SELECT id, name, description FROM categories")]
        suppliers = [dict(row) for row in read_rows(connection, "SELECT id, name, contact_person, phone, email, address FROM suppliers")]
        products = [dict(row) for row in read_rows(connection, "SELECT id, sku, name, category_id, supplier_id, unit_price, quantity, minimum_stock FROM products")]
        transactions = [dict(row) for row in read_rows(connection, "SELECT id, product_id, transaction_type, quantity, transaction_date, notes FROM stock_transactions")]

    mongo = MongoClient(uri, serverSelectionTimeoutMS=15000)
    try:
        mongo.admin.command("ping")
        database = mongo[database_name]
        existing = {name: database[name].count_documents({}) for name in COLLECTIONS}
        if any(existing.values()) and not args.replace:
            populated = ", ".join(f"{name}={count}" for name, count in existing.items() if count)
            raise RuntimeError(
                "Target database already contains records (" + populated + "). "
                "Choose an empty database, or rerun with --replace if replacing its data is intentional."
            )

        if args.replace:
            for name in COLLECTIONS:
                database[name].drop()

        category_docs = [{"_id": row["id"], "name": row["name"], "description": row["description"]}
                         for row in categories]
        supplier_docs = [{
            "_id": row["id"], "name": row["name"], "contactPerson": row["contact_person"],
            "phone": row["phone"], "email": row["email"], "address": row["address"]
        } for row in suppliers]
        product_docs = [{
            "_id": row["id"], "sku": row["sku"], "name": row["name"],
            "categoryId": row["category_id"], "supplierId": row["supplier_id"],
            "unitPrice": row["unit_price"], "quantity": row["quantity"],
            "minimumStock": row["minimum_stock"]
        } for row in products]
        transaction_docs = [{
            "_id": row["id"], "productId": row["product_id"],
            "transactionType": row["transaction_type"], "quantity": row["quantity"],
            "transactionDate": parse_sqlite_datetime(row["transaction_date"]),
            "notes": row["notes"] or ""
        } for row in transactions]

        for name, documents in (
            ("categories", category_docs), ("suppliers", supplier_docs),
            ("products", product_docs), ("stockTransactions", transaction_docs)
        ):
            if documents:
                database[name].insert_many(documents, ordered=True)

        sequence_values = {
            "categories": max((row["id"] for row in categories), default=0),
            "suppliers": max((row["id"] for row in suppliers), default=0),
            "products": max((row["id"] for row in products), default=0),
            "stockTransactions": max((row["id"] for row in transactions), default=0),
        }
        counters = [{"_id": name, "sequence": value} for name, value in sequence_values.items()]
        if counters:
            database["counters"].insert_many(counters)

        print(f"Migration completed into MongoDB database '{database_name}'.")
        print(f"Categories: {len(category_docs)}")
        print(f"Suppliers: {len(supplier_docs)}")
        print(f"Products: {len(product_docs)}")
        print(f"Stock transactions: {len(transaction_docs)}")
        return 0
    finally:
        mongo.close()


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except Exception as error:
        print(f"Migration failed: {error}", file=sys.stderr)
        raise SystemExit(1)
