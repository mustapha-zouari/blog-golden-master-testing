# HTTP Requests

The `.http` files in this directory can be executed from IntelliJ IDEA or VS Code with the REST Client extension.

> [!TIP]
> Use these requests as repeatable scenarios for the invoice creation behavior.

## 📄 Files

| File | Purpose |
| --- | --- |
| `application.http` | Replays business scenarios through REST endpoints |

## ▶️ Recommended Flow

1. Start the application with `./startup.sh -d legacy`.
2. Run scenario requests from `application.http`.

## 🔗 Legacy URLs

`application.http` targets:

- `http://localhost:8080/golden-master-demo/api`
