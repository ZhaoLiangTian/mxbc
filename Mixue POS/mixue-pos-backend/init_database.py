#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
蜜雪点单系统 - 数据库初始化脚本
通过 API 接口插入初始数据，确保密码正确加密
"""

import requests
import json
import time

# 配置
BASE_URL = "http://localhost:8080"
HEADERS = {"Content-Type": "application/json"}


def get_public_key():
    """获取 RSA 公钥"""
    try:
        response = requests.get(f"{BASE_URL}/auth/public-key", headers=HEADERS)
        if response.status_code == 200:
            result = response.json()
            if result['code'] == 200:
                return result['data']['publicKey']
        print("❌ 获取公钥失败")
        return None
    except Exception as e:
        print(f"❌ 获取公钥异常: {e}")
        return None


def rsa_encrypt(password, public_key):
    """
    使用 RSA 公钥加密密码
    注意：这里需要安装 pycryptodome 库
    pip install pycryptodome
    """
    try:
        from Crypto.PublicKey import RSA
        from Crypto.Cipher import PKCS1_v1_5
        import base64
        
        # 如果公钥不是 PEM 格式，转换为 PEM 格式
        if '-----BEGIN PUBLIC KEY-----' not in public_key:
            # 添加 PEM 头尾
            public_key = f"-----BEGIN PUBLIC KEY-----\n{public_key}\n-----END PUBLIC KEY-----"
        
        # 导入公钥
        rsa_key = RSA.import_key(public_key)
        cipher = PKCS1_v1_5.new(rsa_key)
        
        # 加密
        encrypted = cipher.encrypt(password.encode('utf-8'))
        
        # Base64 编码
        encrypted_base64 = base64.b64encode(encrypted).decode('utf-8')
        
        return encrypted_base64
    except ImportError:
        print("❌ 缺少 pycryptodome 库，请先安装: pip install pycryptodome")
        return None
    except Exception as e:
        print(f"❌ RSA 加密失败: {e}")
        import traceback
        traceback.print_exc()
        return None


def register_admin(username, password, public_key):
    """注册管理员"""
    encrypted_password = rsa_encrypt(password, public_key)
    if not encrypted_password:
        return False
    
    data = {
        "username": username,
        "password": encrypted_password
    }
    
    try:
        response = requests.post(
            f"{BASE_URL}/auth/admin/register",
            headers=HEADERS,
            json=data
        )
        result = response.json()
        
        if result['code'] == 200:
            print(f"✅ 管理员注册成功: {username}")
            return True
        else:
            print(f"⚠️  管理员注册失败: {result['message']}")
            return False
    except Exception as e:
        print(f"❌ 管理员注册异常: {e}")
        return False


def register_clerk(username, password, nickname, phone, store_id, public_key):
    """注册店员"""
    encrypted_password = rsa_encrypt(password, public_key)
    if not encrypted_password:
        return False
    
    data = {
        "username": username,
        "password": encrypted_password,
        "nickname": nickname,
        "phone": phone,
        "storeId": store_id
    }
    
    try:
        response = requests.post(
            f"{BASE_URL}/auth/clerk/register",
            headers=HEADERS,
            json=data
        )
        result = response.json()
        
        if result['code'] == 200:
            print(f"✅ 店员注册成功: {username} (店铺ID: {store_id})")
            return True
        else:
            print(f"⚠️  店员注册失败: {result['message']}")
            return False
    except Exception as e:
        print(f"❌ 店员注册异常: {e}")
        return False


def create_test_store():
    """创建测试店铺（直接操作数据库）"""
    print("\n📝 创建测试店铺...")
    
    # 这里需要通过 MyBatis Plus 或其他方式创建
    # 暂时跳过，实际使用时需要实现
    print("⚠️  店铺创建需要通过后端接口或数据库工具手动添加")
    print("   示例 SQL:")
    print("   INSERT INTO store (name, latitude, longitude, status) VALUES ('测试店铺', 39.9042, 116.4074, 1);")


def check_server_status():
    """检查服务器状态"""
    try:
        response = requests.get(f"{BASE_URL}/test/timestamp", timeout=3)
        if response.status_code == 200:
            print("✅ 服务器运行正常")
            return True
        else:
            print("❌ 服务器响应异常")
            return False
    except requests.exceptions.ConnectionError:
        print("❌ 无法连接到服务器，请确保后端已启动")
        return False
    except Exception as e:
        print(f"❌ 检查服务器状态异常: {e}")
        return False


def main():
    """主函数"""
    print("=" * 60)
    print("蜜雪点单系统 - 数据库初始化")
    print("=" * 60)
    
    # 1. 检查服务器状态
    print("\n[1/5] 检查服务器状态...")
    if not check_server_status():
        print("\n❌ 请先启动后端服务: mvn spring-boot:run")
        return
    
    # 2. 获取 RSA 公钥
    print("\n[2/5] 获取 RSA 公钥...")
    public_key = get_public_key()
    if not public_key:
        print("❌ 无法获取公钥，退出")
        return
    print("✅ 公钥获取成功")
    
    # 3. 注册默认管理员
    print("\n[3/5] 注册默认管理员...")
    admin_registered = register_admin("admin", "admin123", public_key)
    
    # 4. 注册测试管理员
    print("\n[4/5] 注册测试管理员...")
    test_admin_registered = register_admin("testadmin", "test123456", public_key)
    
    # 5. 注册测试店员（需要先有店铺）
    print("\n[5/5] 注册测试店员...")
    print("⚠️  注意：店员注册需要先创建店铺")
    print("   请先执行以下 SQL 创建测试店铺:")
    print("   INSERT INTO store (name, latitude, longitude, status) VALUES ('北京旗舰店', 39.9042, 116.4074, 1);")
    print("   然后取消下面代码的注释来注册店员\n")
    
    # 取消注释以注册测试店员
    # clerk_registered = register_clerk("clerk001", "clerk123", "张三", "13800138000", 1, public_key)
    
    # 总结
    print("\n" + "=" * 60)
    print("初始化完成！")
    print("=" * 60)
    print("\n📋 账号信息:")
    if admin_registered:
        print("  ✅ 管理员: admin / admin123")
    if test_admin_registered:
        print("  ✅ 测试管理员: testadmin / test123456")
    
    print("\n💡 下一步:")
    print("  1. 创建测试店铺（执行上面的 SQL）")
    print("  2. 注册测试店员（取消脚本中的注释）")
    print("  3. 访问测试接口验证功能")
    print("  4. 开始开发业务功能")
    print("\n🔗 测试接口:")
    print("  - GET  http://localhost:8080/test/password?password=123456")
    print("  - GET  http://localhost:8080/test/token")
    print("  - GET  http://localhost:8080/test/coordinate")
    print("  - GET  http://localhost:8080/test/rsa")
    print("  - POST http://localhost:8080/auth/admin/login")
    print("=" * 60)


if __name__ == "__main__":
    main()
