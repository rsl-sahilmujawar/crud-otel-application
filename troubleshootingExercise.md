# Troubleshooting Exercise

**Failed Request Explained:** Deleting non-existent user `id=7` (`delete-user` / `operation=delete`) threw `UserNotFoundException` (`User not found with id: 7`) inside `UserService`.

- **Which operation failed?**
  The `delete` (`delete-user`) operation for `user.id=7` failed, as recorded in `LogsOutput` (`Operation failed: operation:delete user.id=7 error:User not found with id: 7`) and `traceOutput` (`operation.name=delete-user`, `user.id=7`).

- **Where did it fail?**
  It failed in `UserService` (`com.example.observability.service.UserService`) when looking up `user.id=7`, throwing `UserNotFoundException` (`User not found with id: 7`).

- **How is the error represented in the trace?**
  In `traceOutput`, the `delete-user` span (`bf3a781aff66ef1fba7beabf1e264ca0`, span `439151f121e0a645`) logs `operation.name=delete-user` and `user.id=7`, while `LoggingSpanExporter`'s single-line output omits span status and exception events (which code records via `StatusCode.ERROR` and `recordException`).

- **Which log belongs to the trace?**
  In `LogsOutput`, the `Operation started` and `Operation failed` entries for `operation=delete user.id=7` share trace ID `f4f42b83edde8a7b987bceb9b106d2a8` and span ID `685f257eaba57756` (note that `LogsOutput` at `11:43:30Z` and `traceOutput` at `16:57:56+05:30` are from different runs, so their trace IDs differ).