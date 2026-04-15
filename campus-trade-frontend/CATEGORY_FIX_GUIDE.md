# 商品分类不显示问题诊断与修复

## 🔍 问题现象

访问商品列表页面时，顶部的商品分类标签没有显示任何分类。

---

## 📋 可能的原因

### 原因1: 数据库中没有分类数据（最常见）
- `tb_category` 表不存在
- 表存在但没有插入分类数据
- 分类数据的 `status` 字段为 0（禁用状态）

### 原因2: 后端服务未启动
- Goods Service 未启动
- 分类接口 `/goods/category/list` 无法访问

### 原因3: 前端API调用失败
- 网络错误
- 接口路径错误
- 响应数据格式不匹配

---

## 🛠️ 诊断步骤

### 步骤1: 检查数据库

```bash
# 连接MySQL
mysql -h 192.168.62.134 -P 3307 -u root -p

# 切换到商品数据库
USE campus_goods;

# 检查分类表是否存在
SHOW TABLES LIKE 'tb_category';

# 如果表存在，检查数据
SELECT * FROM tb_category ORDER BY parent_id, sort;
```

**预期结果**:
- 表应该存在
- 应该有23条记录（6个一级分类 + 17个二级分类）
- status 字段应该为 1

### 步骤2: 测试后端接口

```bash
# 测试分类接口
curl http://localhost:8082/goods/category/list

# 或通过网关测试
curl http://localhost:8080/api/goods/category/list
```

**预期响应**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "name": "数码电子",
      "parentId": 0,
      "sort": 1,
      "children": [
        {"id": 7, "name": "手机", "parentId": 1, ...},
        {"id": 8, "name": "电脑/平板", "parentId": 1, ...}
      ]
    },
    ...
  ]
}
```

### 步骤3: 检查前端Console

1. 按 F12 打开浏览器开发者工具
2. 切换到 Console 标签
3. 刷新商品列表页面
4. 查看是否有错误信息

**可能的错误**:
- `Network Error` - 后端服务未启动
- `404 Not Found` - 接口路径错误
- `500 Internal Server Error` - 后端代码错误

### 步骤4: 检查Network请求

1. 按 F12 打开开发者工具
2. 切换到 Network 标签
3. 刷新页面
4. 查找 `/goods/category/list` 请求
5. 查看请求状态和响应内容

---

## ✅ 修复方案

### 方案1: 执行SQL脚本（推荐）

```bash
# 1. 连接MySQL
mysql -h 192.168.62.134 -P 3307 -u root -p

# 2. 执行修复脚本
source d:/Java/Campus-Trade/campus-trade/docs/sql/fix_category_data.sql;

# 3. 验证结果
USE campus_goods;
SELECT COUNT(*) FROM tb_category;
-- 应该返回 23
```

### 方案2: 手动插入数据

```sql
USE campus_goods;

-- 创建表（如果不存在）
CREATE TABLE IF NOT EXISTS tb_category (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    name        VARCHAR(50) NOT NULL COMMENT '分类名',
    icon        VARCHAR(200) DEFAULT NULL COMMENT '图标URL',
    parent_id   BIGINT      NOT NULL DEFAULT 0 COMMENT '父分类ID，0为顶级',
    sort        INT         NOT NULL DEFAULT 0 COMMENT '排序',
    status      TINYINT     NOT NULL DEFAULT 1 COMMENT '0禁用 1启用',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 插入一级分类
INSERT INTO tb_category (name, parent_id, sort, status) VALUES
('数码电子', 0, 1, 1),
('教材书籍', 0, 2, 1),
('生活用品', 0, 3, 1),
('服装配饰', 0, 4, 1),
('运动健身', 0, 5, 1),
('其他', 0, 99, 1);

-- 插入二级分类
INSERT INTO tb_category (name, parent_id, sort, status) VALUES
('手机', 1, 1, 1),
('电脑/平板', 1, 2, 1),
('耳机音响', 1, 3, 1),
('相机', 1, 4, 1),
('教材', 2, 1, 1),
('考研资料', 2, 2, 1),
('英语学习', 2, 3, 1),
('课外读物', 2, 4, 1),
('家居', 3, 1, 1),
('厨具', 3, 2, 1),
('收纳', 3, 3, 1),
('男装', 4, 1, 1),
('女装', 4, 2, 1),
('鞋子', 4, 3, 1),
('配饰', 4, 4, 1),
('球类', 5, 1, 1),
('健身器材', 5, 2, 1);
```

### 方案3: 重启Goods Service

如果数据库有数据但仍然不显示：

```bash
cd d:\Java\Campus-Trade\campus-trade\campus-trade-goods
mvn spring-boot:run
```

---

## 🧪 验证修复

### 1. 数据库验证

```sql
USE campus_goods;

-- 检查分类总数
SELECT COUNT(*) as total FROM tb_category;
-- 预期: 23

-- 检查一级分类
SELECT * FROM tb_category WHERE parent_id = 0 ORDER BY sort;
-- 预期: 6个一级分类

-- 检查二级分类
SELECT * FROM tb_category WHERE parent_id != 0 ORDER BY parent_id, sort;
-- 预期: 17个二级分类
```

### 2. 接口验证

```bash
# 测试接口
curl http://localhost:8080/api/goods/category/list

# 预期: 返回树形分类数据
```

### 3. 前端验证

1. 访问 http://localhost:3000/home
2. 检查页面顶部是否显示分类标签
3. 应该看到: 数码电子、教材书籍、生活用品、服装配饰、运动健身、其他

---

## 📊 分类数据结构

### 一级分类（6个）

| ID | 名称 | 排序 |
|----|------|------|
| 1 | 数码电子 | 1 |
| 2 | 教材书籍 | 2 |
| 3 | 生活用品 | 3 |
| 4 | 服装配饰 | 4 |
| 5 | 运动健身 | 5 |
| 6 | 其他 | 99 |

### 二级分类（17个）

| 父分类 | 子分类 |
|--------|--------|
| 数码电子 | 手机、电脑/平板、耳机音响、相机 |
| 教材书籍 | 教材、考研资料、英语学习、课外读物 |
| 生活用品 | 家居、厨具、收纳 |
| 服装配饰 | 男装、女装、鞋子、配饰 |
| 运动健身 | 球类、健身器材 |

---

## 🐛 常见问题

### Q1: 执行SQL报错 "Table already exists"

**原因**: 表已存在

**解决**: 
```sql
-- 先删除表再创建
DROP TABLE IF EXISTS tb_category;
-- 然后执行创建语句
```

### Q2: 插入数据时报错 "Duplicate entry"

**原因**: 数据已存在

**解决**:
```sql
-- 清空现有数据
DELETE FROM tb_category;

-- 重新插入
-- 执行上面的INSERT语句
```

### Q3: 接口返回空数组 []

**原因**: 
1. 数据库没有数据
2. 分类的 status 字段为 0

**解决**:
```sql
-- 检查数据
SELECT * FROM tb_category;

-- 如果status为0，更新为1
UPDATE tb_category SET status = 1 WHERE status = 0;
```

### Q4: 前端仍然不显示分类

**原因**: 浏览器缓存

**解决**:
1. 按 Ctrl+F5 强制刷新
2. 或清理浏览器缓存
3. 检查Console是否有错误

---

## 📝 代码逻辑说明

### 后端逻辑

```java
// CategoryServiceImpl.java
@Override
public List<CategoryVO> listTree() {
    // 1. 查询所有status=1的分类，按sort排序
    List<Category> all = list(new LambdaQueryWrapper<Category>()
            .eq(Category::getStatus, 1)
            .orderByAsc(Category::getSort));
    
    // 2. 构建树形结构（从parentId=0开始）
    return buildTree(all, 0L);
}

private List<CategoryVO> buildTree(List<Category> all, Long parentId) {
    return all.stream()
            .filter(c -> parentId.equals(c.getParentId()))  // 筛选子分类
            .map(c -> {
                CategoryVO vo = new CategoryVO();
                BeanUtil.copyProperties(c, vo);
                vo.setChildren(buildTree(all, c.getId()));  // 递归构建
                return vo;
            })
            .collect(Collectors.toList());
}
```

### 前端逻辑

```typescript
// GoodsList.vue
const fetchCategories = async () => {
  const res = await goodsApi.categoryList()
  // 筛选出一级分类（parentId === 0）
  topCategories.value = res.data.filter(c => c.parentId === 0)
}

onMounted(() => {
  fetchCategories()  // 加载分类
  fetchGoods()       // 加载商品
})
```

---

## ✅ 检查清单

- [ ] 数据库 `tb_category` 表存在
- [ ] 表中有23条分类数据
- [ ] 所有分类的 `status = 1`
- [ ] Goods Service 已启动
- [ ] 接口 `/goods/category/list` 返回正确数据
- [ ] 前端Console无错误
- [ ] 页面显示6个一级分类标签

---

## 📞 获取帮助

如果按照以上步骤仍然无法解决，请提供：

1. **数据库查询结果**:
   ```sql
   SELECT * FROM tb_category ORDER BY parent_id, sort;
   ```

2. **接口响应内容**:
   ```bash
   curl http://localhost:8080/api/goods/category/list
   ```

3. **浏览器Console截图**

4. **Network请求详情**

---

**文档版本**: v1.0  
**更新日期**: 2026-04-15
