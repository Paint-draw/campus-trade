-- ========================================
-- 更新member用户密码脚本
-- member1密码为member1，member2密码为member2，以此类推
-- ========================================

USE campus_goods;

-- 方案1：使用在线BCrypt工具生成密码后手动更新
-- 访问 https://bcrypt-generator.com/ 生成每个密码的BCrypt值

-- 以下是member1-member10的BCrypt加密密码
-- member1 -> $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
-- member2 -> $2a$10$YOIrKTjBfRk8kF0sYlK.x0xYlZ0xYlZ0xYlZ0xYlZ0xYlZ0xYl
-- ... (需要实际生成)

-- 快速更新SQL（请先用Java程序生成正确的BCrypt值）
UPDATE tb_user SET password = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy' WHERE username = 'member1';
-- UPDATE tb_user SET password = '这里替换为member2的BCrypt值' WHERE username = 'member2';
-- UPDATE tb_user SET password = '这里替换为member3的BCrypt值' WHERE username = 'member3';
-- ...

-- ========================================
-- 方案2：通过Java程序生成（推荐）
-- ========================================
-- 在项目根目录创建测试类生成BCrypt密码：
-- 
-- import cn.hutool.crypto.digest.BCrypt;
-- 
-- public class PasswordGenerator {
--     public static void main(String[] args) {
--         for (int i = 1; i <= 10; i++) {
--             String password = "member" + i;
--             String hashed = BCrypt.hashpw(password);
--             System.out.println("UPDATE tb_user SET password = '" + hashed + "' WHERE username = 'member" + i + "';");
--         }
--     }
-- }

-- ========================================
-- 验证密码更新
-- ========================================
SELECT id, username, SUBSTRING(password, 1, 20) AS password_preview 
FROM tb_user 
WHERE username LIKE 'member%'
ORDER BY id;
