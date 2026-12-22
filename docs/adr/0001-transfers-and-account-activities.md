# ADR-0001: Store transfers and account activities in separate tables
- Status: Accepted (2026-12-21)
- Context: `accounts` only stores current balance. When customers ask about their transfers, withdrawals,
or deposits, we can't provide any records.
- Options:

| Option                              | Pros | Cons |
|-------------------------------------|---|---|
| A. `transfers` with nullable from/to | Simple schema, all records in one place | `from` is null for deposits and `to` is null for withdrawals; must check both columns to get one account's history |
| B. `transfers` + `activities`       | Each table has one clear purpose; easy to query one account's history | A transfer needs 3 inserts (2 activities, 1 transfer), and all must succeed or fail together |
| C. `activities` only                | Simple schema, easy to query one account's history | Hard to tell which TRANSFER_OUT and TRANSFER_IN belong to the same transfer |

- Decision: Option B. One query on `activities` shows an account's entire history and `transfer_id`
leads to the row that says who sent or received the money.

- Tables:
  - `activities` (account activities): `id`, `account_id`, `amount`, `type` (DEPOSIT, WITHDRAWAL, TRANSFER_IN, TRANSFER_OUT), `balance_after` (account's balance after transaction), `transfer_id` (NULL when `type` is DEPOSIT/WITHDRAWAL), `created_at`
  - `transfers`: `id`, `from_account_id`, `to_account_id`, `amount`, `created_at`

- Consequences: 
  - One transfer makes 5 changes: 3 inserts (2 activities, 1 transfer) and 2 updates (accounts.balance).
  - Atomicity: All 5 changes should be within one transaction. If one fails, everything rolls back to keep the data consistent
  - Concurrency: Simultaneous requests can make the balance wrong, so we will need locking.
  - Duplicate Data: `balance_after` repeats `balance` in accounts, so both updates need to be in a single transaction (atomicity).