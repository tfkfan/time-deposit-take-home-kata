# Time Deposit Refactoring Kata - Take-Home Assignment

## Triggering the endpoints

Run the stack with `./run-build-image.sh` (build the image) then `./run-deploy-cluster.sh up`
(starts PostgreSQL and the app). The app is reachable at **`http://localhost:8080`**.

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI document:** `http://localhost:8080/v3/api-docs`

The API exposes exactly two operations:

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/time-deposits` | Retrieve all time deposits (with their withdrawals). |
| `POST` | `/time-deposits/update-balances` | Recalculate every balance for an optional `date` query parameter (`?date=YYYY-MM-DD`); defaults to today. |

Example:

```bash
curl http://localhost:8080/time-deposits
curl -X POST 'http://localhost:8080/time-deposits/update-balances?date=2024-02-15'
```
Cucumber integration tests are also supported. To run them apply `./run-tests-dev.sh`. Scenario available at /src/test/resources/features/time-deposits.feature

## Important remarks

- TimeDeposit and TimeDepositCalculator should be placed in domain package, but possibly it can break backward compatibility
- The entity Id shouldn't be integer, especially considering highload high-volume data storage when possibly sharding is expected. At least long(bigint) would be better choice, for sharded clusters - UUID/snowflake.
- Unclear task description and conditions - what supposed to happen with code if some extended rule intersects with legacy one in TimeDepositCalculator?
- The nutshell: presence of TimeDepositCalculator is complete headache for entire service
- Added drools new interests rules as sample - the legacy logic is not affected
