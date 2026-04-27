package com.campus.user;

import cn.hutool.crypto.digest.BCrypt;

/**
 * 密码生成工具 - 用于生成测试用户的BCrypt密码
 * 运行此类可以生成member1-member10的BCrypt加密密码和对应的SQL语句
 */
public class PasswordGenerator {
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("Member用户BCrypt密码生成器");
        System.out.println("========================================\n");
        
        System.out.println("-- 复制以下SQL语句到数据库中执行：\n");
        
        for (int i = 1; i <= 10; i++) {
            String password = "member" + i;
            String hashed = BCrypt.hashpw(password);
            
            // 输出SQL语句
            String sql = String.format(
                "UPDATE tb_user SET password = '%s' WHERE username = 'member%d'; -- 密码: %s",
                hashed, i, password
            );
            System.out.println(sql);
        }
        
        System.out.println("\n========================================");
        System.out.println("验证SQL:");
        System.out.println("SELECT id, username, SUBSTRING(password, 1, 30) as pwd_preview FROM tb_user WHERE username LIKE 'member%' ORDER BY id;");
        System.out.println("========================================");
    }
}
