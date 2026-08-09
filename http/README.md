# HTTP Requests

The `.http` files in this directory can be executed from IntelliJ IDEA or VS Code with the REST Client extension.

> [!TIP]
> Use these requests as repeatable scenarios for the golden master capture step.

## 📄 Files

| File | Purpose |
| --- | --- |
| `application.http` | Replays business scenarios through REST endpoints |
| `facade-traces.http` | Cleans, downloads, and inspects facade call traces |

## ▶️ Recommended Flow

1. Start the application with `./startup.sh -d legacy` or `./startup.sh -d refactored`.
2. Run `DELETE /facade-traces` from `facade-traces.http`.
3. Run scenario requests from `application.http`.
4. Run `GET /facade-traces` from `facade-traces.http` and save the ZIP response.

## 🔗 Refactored URLs

`application.http` targets:

- `http://localhost:8080/invoicing/api`
- `http://localhost:8080/order-management/api`

`facade-traces.http` targets:

- `http://localhost:8080/invoicing/api`

## 🧹 Trace Delete Response

The delete endpoint returns a JSON summary:

```json
{
  "directory": "/tmp/facade-call-traces",
  "numberOfFiles": 2,
  "files": [
    {
      "name": "example.json",
      "size": 512
    }
  ]
}
```
