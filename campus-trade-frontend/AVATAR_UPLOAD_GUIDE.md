# 用户头像上传功能实现文档

## ✅ 功能说明

实现了点击用户头像即可上传新头像的功能，支持以下特性：
- 点击头像触发文件选择
- 鼠标悬停显示"更换头像"提示
- 自动验证文件类型和大小
- 上传到阿里云OSS
- 自动更新数据库和用户信息

---

## 📋 修改的文件

### 前端修改

#### 1. **user.ts** - 添加头像上传API
```typescript
uploadAvatar: (file: File) => {
  const form = new FormData()
  form.append('file', file)
  return request.post<any, string>('/user/avatar/upload', form, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}
```

#### 2. **Profile.vue** - 添加头像上传UI和逻辑

**新增功能**:
- 头像外层包裹可点击的div
- 鼠标悬停显示半透明遮罩和相机图标
- 隐藏的文件输入框
- 文件验证（类型、大小）
- 上传并自动保存

**核心代码**:
```vue
<div class="avatar-wrapper" @click="triggerAvatarUpload">
  <el-avatar :src="form.avatar" :size="90">
    {{ form.nickname?.charAt(0) }}
  </el-avatar>
  <div class="avatar-overlay">
    <el-icon :size="24"><Camera /></el-icon>
    <span>更换头像</span>
  </div>
</div>
<input
  ref="avatarInput"
  type="file"
  accept="image/*"
  style="display: none"
  @change="handleAvatarChange"
/>
```

**上传逻辑**:
```typescript
const handleAvatarChange = async (event: Event) => {
  const file = target.files?.[0]
  
  // 验证文件类型
  if (!file.type.startsWith('image/')) {
    ElMessage.error('请选择图片文件')
    return
  }
  
  // 验证文件大小（5MB）
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('头像大小不能超过5MB')
    return
  }
  
  // 上传头像
  const avatarUrl = await userApi.uploadAvatar(file)
  
  // 更新表单
  form.avatar = avatarUrl
  
  // 保存到服务器
  await userApi.updateUserInfo({ avatar: avatarUrl })
  
  // 刷新 store
  const userVO = await userApi.getUserInfo()
  userStore.setUserInfo(userVO)
  
  ElMessage.success('头像更新成功')
}
```

**样式**:
```css
.avatar-wrapper {
  position: relative;
  display: inline-block;
  cursor: pointer;
  border-radius: 50%;
  overflow: hidden;
}

.avatar-wrapper:hover .avatar-overlay {
  opacity: 1;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: white;
  opacity: 0;
  transition: opacity 0.3s;
  font-size: 12px;
  gap: 4px;
}
```

---

### 后端修改

#### 1. **pom.xml** - 添加OSS依赖
```xml
<dependency>
    <groupId>com.aliyun.oss</groupId>
    <artifactId>aliyun-sdk-oss</artifactId>
    <version>3.17.4</version>
</dependency>
```

#### 2. **OssConfig.java** - OSS配置类（新建）
```java
@Data
@Configuration
@ConfigurationProperties(prefix = "aliyun.oss")
public class OssConfig {
    private String endpoint;
    private String accessKeyId;
    private String accessKeySecret;
    private String bucketName;
    private String urlPrefix;

    @Bean
    public OSS ossClient() {
        return new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
    }
}
```

#### 3. **application.yml** - 添加OSS配置
```yaml
aliyun:
  oss:
    endpoint: oss-cn-hangzhou.aliyuncs.com
    access-key-id: your-access-key-id
    access-key-secret: your-access-key-secret
    bucket-name: campus-trade
    url-prefix: https://campus-trade.oss-cn-hangzhou.aliyuncs.com/
```

#### 4. **UserController.java** - 添加头像上传接口
```java
@Operation(summary = "上传头像")
@PostMapping("/avatar/upload")
public Result<String> uploadAvatar(
        @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
        @RequestParam("file") MultipartFile file) {
    return Result.success(userService.uploadAvatar(userId, file));
}
```

#### 5. **UserService.java** - 添加接口定义
```java
String uploadAvatar(Long userId, MultipartFile file);
```

#### 6. **UserServiceImpl.java** - 实现上传逻辑

**核心代码**:
```java
@Override
public String uploadAvatar(Long userId, MultipartFile file) {
    // 验证用户存在
    User user = getById(userId);
    if (user == null) {
        throw new BusinessException(ResultCode.USER_NOT_FOUND);
    }

    // 校验文件
    if (file.isEmpty()) {
        throw new BusinessException(ResultCode.FILE_UPLOAD_FAIL);
    }
    if (file.getSize() > AVATAR_MAX_SIZE) {
        throw new BusinessException(400, "头像大小不能超过5MB");
    }
    
    // 验证文件类型
    String contentType = file.getContentType();
    boolean typeOk = false;
    for (String type : ALLOWED_TYPES) {
        if (type.equals(contentType)) {
            typeOk = true;
            break;
        }
    }
    if (!typeOk) {
        throw new BusinessException(ResultCode.FILE_TYPE_NOT_SUPPORT);
    }

    // 生成唯一文件名
    String originalName = file.getOriginalFilename();
    String suffix = originalName != null && originalName.contains(".")
            ? originalName.substring(originalName.lastIndexOf(".")) : ".jpg";
    String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
    String objectName = "user/avatars/" + date + "/" + userId + "_" + UUID.randomUUID() + suffix;

    try {
        // 上传到OSS
        ossClient.putObject(bucketName, objectName, file.getInputStream());
        String url = urlPrefix + objectName;
        
        // 更新用户头像URL
        user.setAvatar(url);
        updateById(user);

        return url;
    } catch (IOException e) {
        throw new BusinessException(ResultCode.FILE_UPLOAD_FAIL);
    }
}
```

---

## 🔧 配置说明

### 阿里云OSS配置

需要修改 `application.yml` 中的OSS配置：

```yaml
aliyun:
  oss:
    endpoint: oss-cn-hangzhou.aliyuncs.com  # 改为你的OSS endpoint
    access-key-id: your-access-key-id        # 改为你的AccessKey ID
    access-key-secret: your-access-key-secret # 改为你的AccessKey Secret
    bucket-name: campus-trade                # 改为你的Bucket名称
    url-prefix: https://campus-trade.oss-cn-hangzhou.aliyuncs.com/ # 改为你的访问域名
```

### 获取OSS配置信息

1. 登录阿里云控制台
2. 进入对象存储OSS
3. 创建Bucket（如果还没有）
4. 获取Endpoint和Bucket名称
5. 创建AccessKey（AccessKey管理）

---

## 📊 文件存储结构

```
OSS Bucket
└── user/
    └── avatars/
        └── 2026/
            └── 04/
                └── 15/
                    ├── 123_abc-def-ghi.jpg
                    ├── 456_jkl-mno-pqr.png
                    └── ...
```

**文件名规则**: `{userId}_{UUID}.{suffix}`

---

## 🎯 使用流程

1. **用户点击头像**
   - 触发文件选择对话框

2. **选择图片文件**
   - 支持格式：JPEG、PNG、GIF、WebP
   - 大小限制：5MB以内

3. **自动上传**
   - 前端验证文件
   - 发送到后端接口
   - 后端上传到OSS
   - 更新数据库头像URL

4. **更新显示**
   - 刷新用户信息Store
   - 页面自动显示新头像
   - 显示成功提示

---

## ✅ 验证清单

- [x] 前端添加头像上传API
- [x] 前端添加点击头像触发上传
- [x] 前端添加鼠标悬停提示效果
- [x] 前端验证文件类型和大小
- [x] 后端添加OSS依赖
- [x] 后端添加OSS配置类
- [x] 后端添加头像上传接口
- [x] 后端实现上传逻辑
- [x] 后端自动更新数据库
- [x] 上传后自动刷新用户信息

---

## 🐛 常见问题

### Q1: 上传失败，提示"请选择正确的OSS配置"

**解决**: 检查 `application.yml` 中的OSS配置是否正确

### Q2: 上传成功但头像不更新

**解决**: 
1. 检查浏览器缓存
2. 按 Ctrl+F5 强制刷新
3. 检查Store是否更新

### Q3: 文件类型不支持

**解决**: 确保上传的是JPEG、PNG、GIF或WebP格式的图片

### Q4: 文件大小超过限制

**解决**: 头像大小不能超过5MB，请压缩图片后重试

---

## 📝 注意事项

1. **OSS配置安全**
   - 不要将AccessKey提交到代码仓库
   - 建议使用环境变量或配置中心

2. **旧头像处理**
   - 当前实现不删除旧头像文件
   - 可以添加定时任务清理无用文件

3. **CDN加速**
   - 建议为OSS Bucket配置CDN
   - 提高头像加载速度

4. **头像裁剪**
   - 当前不支持头像裁剪
   - 后续可以添加裁剪功能

---

**文档版本**: v1.0  
**更新日期**: 2026-04-15
