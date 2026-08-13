# Banking System — Accenture JFS Hands-On Mock

This is intentionally structured as a hands-on exam project.

## What is already completed
- React/Vite frontend
- UI and Axios integration
- Spring Boot project structure
- Entities
- Repositories
- DTOs
- Controller endpoints
- Exception handler
- H2 database configuration

## What YOU must implement
Open:
`backend/src/main/java/com/accenture/mock/banking/service/BankingService.java`

There are 7 TODOs:
1. Create account
2. Find account
3. Deposit
4. Withdraw + insufficient balance
5. Check balance
6. Transfer money
7. Transaction history

Do NOT change the frontend to solve the TODOs.

## Run backend
Open terminal in `backend`:

```text
mvn spring-boot:run
```

Backend:
http://localhost:8080

## Run frontend
Open another terminal in `frontend`:

```text
npm install
npm run dev
```

Frontend:
http://localhost:5173

## Important
The frontend is complete. If the backend TODOs are not implemented, the UI will receive errors.
This is intentional so you can practice the hands-on assessment style.

## Suggested test sequence
1. Create two accounts.
2. Find each account.
3. Deposit into account 1.
4. Withdraw from account 1.
5. Try withdrawing more than the balance.
6. Transfer money from account 1 to account 2.
7. Check both balances.
8. View transaction history.

## Database
H2 file database is used so you do not need MySQL just to run this mock.
