### Create user
```
2026-12-16T11:40:32.6Z INFO 'Operation started: operation=create' : d294be2ad39f8edd9014ba310906e491 4462d62bb45842e1 [scopeInfo: com.example.observability.service.UserService:] {}
2026-12-16T11:40:32.633Z INFO 'Operation success: operation=create' : d294be2ad39f8edd9014ba310906e491 4462d62bb45842e1 [scopeInfo: com.example.observability.service.UserService:] {}
```

### Get User
```
2026-12-16T11:41:36.91Z INFO 'Operation started: operation=get user.id=4' : feed6b7a87f8dbe802ef59e6d3994e72 d1465a2a131a8075 [scopeInfo: com.example.observability.service.UserService:] {}
2026-12-16T11:41:36.93Z INFO 'Operation success: operation=get user.id=4' : feed6b7a87f8dbe802ef59e6d3994e72 d1465a2a131a8075 [scopeInfo: com.example.observability.service.UserService:] {}

2026-12-16T11:41:41.095Z INFO 'Operation started: operation=get user.id=7' : 721254e771394de8db998ed48dc5b77a 0b816b0c95af037a [scopeInfo: com.example.observability.service.UserService:] {}
2026-12-16T11:41:41.097Z ERROR 'Operation failed: operation:get user.id=7 error:User not found with id: 7' : 721254e771394de8db998ed48dc5b77a 0b816b0c95af037a [scopeInfo: com.example.observability.service.UserService:] {}
```

### Delete User
```
2026-12-16T11:43:30.088Z INFO 'Operation started: operation=delete user.id=7' : f4f42b83edde8a7b987bceb9b106d2a8 685f257eaba57756 [scopeInfo: com.example.observability.service.UserService:] {}
2026-12-16T11:43:30.091Z ERROR 'Operation failed: operation:delete user.id=7 error:User not found with id: 7' : f4f42b83edde8a7b987bceb9b106d2a8 685f257eaba57756 [scopeInfo: com.example.observability.service.UserService:] {}

2026-12-16T11:43:32.559Z INFO 'Operation started: operation=delete user.id=4' : 47d4981d8602447ef794eb982342af12 244d9ae1c23c18dd [scopeInfo: com.example.observability.service.UserService:] {}
2026-12-16T11:43:32.566Z INFO 'Operation success: operation=delete user.id=4' : 47d4981d8602447ef794eb982342af12 244d9ae1c23c18dd [scopeInfo: com.example.observability.service.UserService:] {}
```