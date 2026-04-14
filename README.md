# YONO APP API

## Features

- Register account with username, password, email, mobile number and minimum initial deposit 1000
- Login with username and password and receive JWT token
- Secure all account APIs using JWT
- Deposit, withdraw, transfer money using account number
- Check balance
- Update email/mobile
- Opt for one debit card, one cheque book and one passbook
- Close account

## Main Endpoints

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/accounts/me/balance`
- `POST /api/accounts/me/deposit`
- `POST /api/accounts/me/withdraw`
- `POST /api/accounts/me/transfer`
- `PATCH /api/accounts/me/contact`
- `POST /api/accounts/me/services`
- `DELETE /api/accounts/me`

## Run

```bash
./mvnw spring-boot:run
```

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

## Test

```bash
./mvnw test
```

Windows PowerShell:

```powershell
.\mvnw.cmd test
```

