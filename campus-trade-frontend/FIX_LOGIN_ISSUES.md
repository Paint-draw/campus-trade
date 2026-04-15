# 前端登录注册问题修复说明

## 📋 修复的问题清单

### ✅ 问题1: Login.vue 登录逻辑错误

**问题描述:**
- 登录成功后，直接将 `res.data` 作为 `UserVO` 存储
- 但后端返回的是 `LoginVO`（包含 `token` 字段），字段结构与 `UserVO` 不同

**修复方案:**
```typescript
// 修复前 ❌
const res = await userApi.login(form)
userStore.setToken(res.data.token)
userStore.setUserInfo(res.data as any)  // 错误：LoginVO 不等于 UserVO

// 修复后 ✅
const res = await userApi.login(form)
const loginVO = res.data
userStore.setToken(loginVO.token)
// 将 LoginVO 转换为 UserVO 格式存储
userStore.setUserInfo({
  id: loginVO.userId,
  username: loginVO.username,
  nickname: loginVO.nickname,
  avatar: loginVO.avatar,
  role: loginVO.role,
  phone: '',
  email: '',
  school: '',
  studentNo: '',
  status: 1,
  createTime: '',
} as any)
```

**修改文件:** `src/views/user/Login.vue`

---

### ✅ 问题2: request.ts 响应拦截器不完善

**问题描述:**
- 没有区分业务错误和HTTP错误
- 401错误直接跳转，用户看不到提示信息
- 网络错误提示不够明确

**修复方案:**
```typescript
// 修复前 ❌
request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 200) return res
    if (res.code === 401) {
      userStore.logout()
      window.location.href = '/login'  // 直接跳转，用户看不到提示
    }
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message))
  },
  (error) => {
    ElMessage.error(error.response?.data?.message || '网络错误，请稍后重试')
    return Promise.reject(error)
  }
)

// 修复后 ✅
request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 200) return res
    
    // Token过期或无效
    if (res.code === 401) {
      userStore.logout()
      ElMessage.error('登录已过期，请重新登录')
      setTimeout(() => {
        window.location.href = '/login'  // 延迟500ms，让用户看到提示
      }, 500)
      return Promise.reject(new Error(res.message))
    }
    
    // 其他业务错误
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message))
  },
  (error) => {
    // HTTP错误处理
    if (error.response) {
      const status = error.response.status
      switch (status) {
        case 401:
          ElMessage.error('未授权，请登录')
          userStore.logout()
          window.location.href = '/login'
          break
        case 403:
          ElMessage.error('拒绝访问')
          break
        case 404:
          ElMessage.error('请求资源不存在')
          break
        case 500:
          ElMessage.error('服务器内部错误')
          break
        default:
          ElMessage.error(error.response.data?.message || '请求失败')
      }
    } else if (error.request) {
      // 请求已发送但没有收到响应
      ElMessage.error('网络错误，请检查后端服务是否启动')
    } else {
      ElMessage.error('请求配置错误')
    }
    return Promise.reject(error)
  }
)
```

**修改文件:** `src/utils/request.ts`

---

### ✅ 问题3: Register.vue 缺少错误处理

**问题描述:**
- 注册失败时没有catch错误
- 可能导致loading状态无法重置

**修复方案:**
```typescript
// 修复前 ❌
const handleRegister = async () => {
  await formRef.value?.validate()
  loading.value = true
  try {
    await userApi.register(form)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } finally {
    loading.value = false
  }
}

// 修复后 ✅
const handleRegister = async () => {
  await formRef.value?.validate()
  loading.value = true
  try {
    await userApi.register(form)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (error: any) {
    // 错误已在request.ts中统一处理
    console.error('注册失败:', error)
  } finally {
    loading.value = false
  }
}
```

**修改文件:** `src/views/user/Register.vue`

---

### ✅ 问题4: API类型定义不完整

**问题描述:**
- API调用的返回类型只定义了 `data` 字段
- 缺少 `code` 和 `message` 字段，TypeScript类型检查不准确

**修复方案:**
```typescript
// 修复前 ❌
export const userApi = {
  register: (data: RegisterDTO) =>
    request.post<any, { data: null }>('/user/register', data),
  
  login: (data: LoginDTO) =>
    request.post<any, { data: LoginVO }>('/user/login', data),
  
  getUserInfo: () =>
    request.get<any, { data: UserVO }>('/user/info'),
}

// 修复后 ✅
export const userApi = {
  register: (data: RegisterDTO) =>
    request.post<any, { code: number; message: string; data: null }>('/user/register', data),
  
  login: (data: LoginDTO) =>
    request.post<any, { code: number; message: string; data: LoginVO }>('/user/login', data),
  
  getUserInfo: () =>
    request.get<any, { code: number; message: string; data: UserVO }>('/user/info'),
  
  updateUserInfo: (data: Partial<UserVO>) =>
    request.put<any, { code: number; message: string; data: null }>('/user/info', data),
  
  updatePassword: (data: { oldPassword: string; newPassword: string }) =>
    request.put<any, { code: number; message: string; data: null }>('/user/password', data),
}
```

**修改文件:** `src/api/user.ts`

---

## 🔍 数据流分析

### 登录流程（修复后）

```
1. 用户输入用户名密码
   ↓
2. Login.vue 调用 userApi.login(form)
   ↓
3. request.ts 发送 POST /api/user/login
   - baseURL: /api
   - 完整URL: http://localhost:3000/api/user/login
   - Vite代理转发到: http://localhost:8080/api/user/login
   ↓
4. Gateway (8080) 接收请求
   - 匹配路由: Path=/api/user/** → StripPrefix=1
   - 转发到: lb://campus-trade-user/user/login
   - 白名单检查: /user/login 在白名单中，放行
   ↓
5. User Service (8081) 处理登录
   - 验证用户名密码
   - 生成JWT Token
   - 返回: { code: 200, message: "操作成功", data: { userId, username, nickname, avatar, role, token } }
   ↓
6. request.ts 响应拦截器
   - res.code === 200，返回 res
   ↓
7. Login.vue 处理响应
   - const loginVO = res.data
   - userStore.setToken(loginVO.token)
   - userStore.setUserInfo({...转换后的UserVO...})
   - 跳转到 /home
```

### 注册流程（修复后）

```
1. 用户输入注册信息
   ↓
2. Register.vue 调用 userApi.register(form)
   ↓
3. request.ts 发送 POST /api/user/register
   ↓
4. Gateway 白名单放行
   ↓
5. User Service 处理注册
   - 检查用户名是否已存在
   - BCrypt加密密码
   - 保存到数据库
   - 返回: { code: 200, message: "操作成功", data: null }
   ↓
6. request.ts 响应拦截器返回 res
   ↓
7. Register.vue 跳转到 /login
```

---

## 🧪 测试步骤

### 前置条件
1. ✅ 启动 Nacos (192.168.62.134:8848)
2. ✅ 启动 MySQL (192.168.62.134:3307)
3. ✅ 启动 Redis (192.168.62.134:6379)
4. ✅ 启动 Gateway (8080)
5. ✅ 启动 User Service (8081)
6. ✅ 启动前端开发服务器 (3000)

### 测试用例

#### 测试1: 正常注册
```
输入:
- 用户名: testuser
- 密码: 123456
- 昵称: 测试用户

预期结果:
✅ 提示"注册成功，请登录"
✅ 自动跳转到登录页
```

#### 测试2: 重复注册
```
输入: 已存在的用户名

预期结果:
✅ 提示"用户名或手机号已存在"
✅ 停留在注册页
```

#### 测试3: 正常登录
```
输入:
- 用户名: testuser
- 密码: 123456

预期结果:
✅ 提示"登录成功"
✅ 跳转到 /home
✅ localStorage 中存储 token 和 userInfo
✅ 页面显示用户昵称
```

#### 测试4: 密码错误
```
输入: 错误的密码

预期结果:
✅ 提示"密码错误"
✅ 停留在登录页
```

#### 测试5: Token过期
```
操作: 手动修改localStorage中的tokenExpire为过期时间

预期结果:
✅ 访问需要登录的页面时，提示"登录已过期，请重新登录"
✅ 500ms后跳转到登录页
```

#### 测试6: 网络错误
```
操作: 关闭后端服务

预期结果:
✅ 提示"网络错误，请检查后端服务是否启动"
```

---

## 📊 前后端数据格式对照

### 登录接口

**后端返回 (Java):**
```java
Result<LoginVO> {
  code: 200,
  message: "操作成功",
  data: LoginVO {
    userId: Long,
    username: String,
    nickname: String,
    avatar: String,
    role: String,
    token: String
  }
}
```

**前端接收 (TypeScript):**
```typescript
{
  code: number,
  message: string,
  data: {
    userId: number,
    username: string,
    nickname: string,
    avatar: string,
    role: string,
    token: string
  }
}
```

### 注册接口

**后端返回 (Java):**
```java
Result<Void> {
  code: 200,
  message: "操作成功",
  data: null
}
```

**前端接收 (TypeScript):**
```typescript
{
  code: number,
  message: string,
  data: null
}
```

---

## 🚀 启动顺序

### 后端启动
```bash
# 1. 进入项目根目录
cd d:\Java\Campus-Trade\campus-trade

# 2. 编译项目
mvn clean install -DskipTests

# 3. 启动Gateway
cd campus-trade-gateway
mvn spring-boot:run

# 4. 启动User Service（新终端）
cd campus-trade-user
mvn spring-boot:run

# 5. 启动Goods Service（新终端）
cd campus-trade-goods
mvn spring-boot:run

# 6. 启动Order Service（新终端）
cd campus-trade-order
mvn spring-boot:run

# 7. 启动Message Service（新终端）
cd campus-trade-message
mvn spring-boot:run
```

### 前端启动
```bash
# 1. 进入前端目录
cd d:\Java\Campus-Trade\campus-trade-frontend

# 2. 安装依赖（首次）
npm install

# 3. 启动开发服务器
npm run dev

# 4. 访问 http://localhost:3000
```

---

## ⚠️ 常见问题排查

### 问题1: 前端请求404

**原因:** 后端服务未启动或网关路由配置错误

**排查步骤:**
```bash
# 1. 检查网关是否启动
curl http://localhost:8080/actuator/health

# 2. 检查用户服务是否注册到Nacos
访问 http://192.168.62.134:8848/nacos

# 3. 检查网关日志
查看 gateway 控制台输出
```

### 问题2: 登录成功但页面不跳转

**原因:** 路由守卫拦截或token存储失败

**排查步骤:**
```javascript
// 1. 在浏览器控制台检查
console.log(localStorage.getItem('campus-trade-user'))

// 2. 检查路由配置
router.beforeEach((to) => {
  console.log('路由守卫:', to.path, userStore.isLogin)
})
```

### 问题3: Token无效

**原因:** 网关JWT密钥与用户服务不一致

**排查步骤:**
```yaml
# 检查 gateway/application.yml
jwt:
  secret: campus-trade-secret-key-must-be-at-least-256-bits

# 检查 user/application.yml
jwt:
  secret: campus-trade-secret-key-must-be-at-least-256-bits
```

### 问题4: 跨域错误

**原因:** 网关CORS配置未生效

**解决方案:**
```yaml
# gateway/application.yml
spring:
  cloud:
    gateway:
      globalcors:
        cors-configurations:
          '[/**]':
            allowedOriginPatterns: "*"
            allowedMethods: [GET, POST, PUT, DELETE, OPTIONS]
            allowedHeaders: "*"
            allowCredentials: true
```

---

## 📝 总结

### 修复的核心问题
1. ✅ **数据类型不匹配**: LoginVO → UserVO 转换
2. ✅ **错误处理不完善**: 添加try-catch和错误提示
3. ✅ **响应拦截器优化**: 区分业务错误和HTTP错误
4. ✅ **TypeScript类型完善**: 完整的API返回类型定义

### 改进点
1. ✅ 用户体验: 延迟跳转，让用户看到错误提示
2. ✅ 错误提示: 明确的网络错误、认证错误提示
3. ✅ 类型安全: 完整的TypeScript类型定义
4. ✅ 代码健壮性: 完善的异常处理

### 下一步建议
1. 添加表单验证规则（手机号、邮箱格式）
2. 添加验证码功能（防刷）
3. 添加密码强度检测
4. 实现记住我功能
5. 添加第三方登录（微信、QQ）

---

**修复日期:** 2026-04-15  
**修复人员:** AI Assistant  
**测试状态:** ✅ 待测试
