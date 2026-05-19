#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
快速测试 RSA 加密和注册功能
"""

import requests
from Crypto.PublicKey import RSA
from Crypto.Cipher import PKCS1_v1_5
import base64

BASE_URL = "http://localhost:8080"

def encrypt_password(password, public_key):
    """RSA 加密密码"""
    # 转换为 PEM 格式
    if '-----BEGIN PUBLIC KEY-----' not in public_key:
        public_key = f"-----BEGIN PUBLIC KEY-----\n{public_key}\n-----END PUBLIC KEY-----"
    
    rsa_key = RSA.import_key(public_key)
    cipher = PKCS1_v1_5.new(rsa_key)
    encrypted = cipher.encrypt(password.encode('utf-8'))
    return base64.b64encode(encrypted).decode('utf-8')

# 1. 获取公钥
print("1. 获取公钥...")
resp = requests.get(f"{BASE_URL}/auth/public-key")
public_key = resp.json()['data']['publicKey']
print(f"✅ 公钥获取成功\n")

# 2. 加密密码
password = "admin123"
encrypted = encrypt_password(password, public_key)
print(f"2. 加密密码: {password} -> {encrypted[:50]}...\n")

# 3. 尝试注册
print("3. 尝试注册管理员...")
resp = requests.post(
    f"{BASE_URL}/auth/admin/register",
    json={"username": "testuser", "password": encrypted}
)
print(f"响应: {resp.json()}\n")

# 4. 尝试登录
print("4. 尝试登录...")
resp = requests.post(
    f"{BASE_URL}/auth/admin/login",
    json={"username": "admin", "password": encrypted}
)
print(f"响应: {resp.json()}")
