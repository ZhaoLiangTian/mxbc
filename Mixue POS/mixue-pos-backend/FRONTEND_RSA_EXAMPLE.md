# 前端 RSA 密码加密示例

## 概述

为了保障密码传输安全，前端在发送登录/注册请求前，需要使用 RSA 公钥对密码进行加密。

## 使用流程

1. **获取公钥**：调用 `/auth/public-key` 接口获取 RSA 公钥
2. **加密密码**：使用公钥对密码进行 RSA 加密
3. **发送请求**：将加密后的密码发送到后端

## JavaScript 实现示例

### 方法一：使用 jsrsasign 库（推荐）

```javascript
// 安装依赖
npm install jsrsasign

// 导入
import { KJUR, KEYUTIL } from 'jsrsasign';

/**
 * 使用 RSA 公钥加密密码
 */
async function encryptPassword(password) {
    // 1. 获取公钥
    const response = await fetch('http://localhost:8080/auth/public-key');
    const result = await response.json();
    const publicKey = result.data.publicKey;
    
    // 2. 使用公钥加密
    const rsa = new KJUR.crypto.Cipher({
        cipher: 'RSA',
        padding: 'PKCS1'
    });
    
    rsa.initEncrypt(publicKey);
    const encrypted = rsa.encrypt(password);
    
    // 3. 转换为 Base64
    const encryptedBase64 = KJUR.hextob64(encrypted);
    
    return encryptedBase64;
}

// 使用示例
async function login(username, password) {
    const encryptedPassword = await encryptPassword(password);
    
    const response = await fetch('http://localhost:8080/auth/admin/login', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({
            username: username,
            password: encryptedPassword
        })
    });
    
    return await response.json();
}
```

### 方法二：使用 node-rsa 库

```javascript
// 安装依赖
npm install node-rsa

// 导入
const NodeRSA = require('node-rsa');

/**
 * 使用 RSA 公钥加密密码
 */
async function encryptPassword(password) {
    // 1. 获取公钥
    const response = await fetch('http://localhost:8080/auth/public-key');
    const result = await response.json();
    const publicKey = result.data.publicKey;
    
    // 2. 创建 RSA 实例
    const key = new NodeRSA();
    key.importKey(publicKey, 'pkcs8-public-pem');
    
    // 3. 加密并转为 Base64
    const encrypted = key.encrypt(password, 'base64');
    
    return encrypted;
}
```

### 方法三：使用 Web Crypto API（原生，无需依赖）

```javascript
/**
 * 使用 Web Crypto API 进行 RSA 加密
 */
async function encryptPassword(password) {
    // 1. 获取公钥
    const response = await fetch('http://localhost:8080/auth/public-key');
    const result = await response.json();
    const publicKeyPem = result.data.publicKey;
    
    // 2. 导入公钥
    const publicKey = await importPublicKey(publicKeyPem);
    
    // 3. 加密
    const encoder = new TextEncoder();
    const data = encoder.encode(password);
    
    const encrypted = await crypto.subtle.encrypt(
        {
            name: 'RSA-OAEP'
        },
        publicKey,
        data
    );
    
    // 4. 转为 Base64
    const encryptedArray = new Uint8Array(encrypted);
    const encryptedBase64 = btoa(String.fromCharCode(...encryptedArray));
    
    return encryptedBase64;
}

/**
 * 将 PEM 格式的公钥导入为 CryptoKey
 */
async function importPublicKey(pem) {
    // 去除 PEM 头尾
    const pemContents = pem
        .replace('-----BEGIN PUBLIC KEY-----', '')
        .replace('-----END PUBLIC KEY-----', '')
        .replace(/\s/g, '');
    
    // Base64 解码
    const binaryDer = Uint8Array.from(atob(pemContents), c => c.charCodeAt(0));
    
    // 导入密钥
    return await crypto.subtle.importKey(
        'spki',
        binaryDer,
        {
            name: 'RSA-OAEP',
            hash: 'SHA-256'
        },
        true,
        ['encrypt']
    );
}
```

## Vue3 完整示例

```vue
<template>
  <div class="login-form">
    <input v-model="username" placeholder="用户名" />
    <input v-model="password" type="password" placeholder="密码" />
    <button @click="handleLogin">登录</button>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { KJUR } from 'jsrsasign';

const username = ref('');
const password = ref('');

// 获取公钥
async function getPublicKey() {
  const response = await fetch('http://localhost:8080/auth/public-key');
  const result = await response.json();
  return result.data.publicKey;
}

// 加密密码
async function encryptPassword(pwd) {
  const publicKey = await getPublicKey();
  
  const rsa = new KJUR.crypto.Cipher({
    cipher: 'RSA',
    padding: 'PKCS1'
  });
  
  rsa.initEncrypt(publicKey);
  const encrypted = rsa.encrypt(pwd);
  
  return KJUR.hextob64(encrypted);
}

// 登录处理
async function handleLogin() {
  try {
    const encryptedPassword = await encryptPassword(password.value);
    
    const response = await fetch('http://localhost:8080/auth/admin/login', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        username: username.value,
        password: encryptedPassword
      })
    });
    
    const result = await response.json();
    
    if (result.code === 200) {
      // 保存 Token
      localStorage.setItem('token', result.data.token);
      console.log('登录成功');
    } else {
      console.error('登录失败:', result.message);
    }
  } catch (error) {
    console.error('登录异常:', error);
  }
}
</script>
```

## React 完整示例

```jsx
import React, { useState } from 'react';
import { KJUR } from 'jsrsasign';

function LoginForm() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');

  // 获取公钥
  const getPublicKey = async () => {
    const response = await fetch('http://localhost:8080/auth/public-key');
    const result = await response.json();
    return result.data.publicKey;
  };

  // 加密密码
  const encryptPassword = async (pwd) => {
    const publicKey = await getPublicKey();
    
    const rsa = new KJUR.crypto.Cipher({
      cipher: 'RSA',
      padding: 'PKCS1'
    });
    
    rsa.initEncrypt(publicKey);
    const encrypted = rsa.encrypt(pwd);
    
    return KJUR.hextob64(encrypted);
  };

  // 登录处理
  const handleLogin = async () => {
    try {
      const encryptedPassword = await encryptPassword(password);
      
      const response = await fetch('http://localhost:8080/auth/admin/login', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({
          username,
          password: encryptedPassword
        })
      });
      
      const result = await response.json();
      
      if (result.code === 200) {
        localStorage.setItem('token', result.data.token);
        console.log('登录成功');
      } else {
        console.error('登录失败:', result.message);
      }
    } catch (error) {
      console.error('登录异常:', error);
    }
  };

  return (
    <div className="login-form">
      <input
        value={username}
        onChange={(e) => setUsername(e.target.value)}
        placeholder="用户名"
      />
      <input
        value={password}
        onChange={(e) => setPassword(e.target.value)}
        type="password"
        placeholder="密码"
      />
      <button onClick={handleLogin}>登录</button>
    </div>
  );
}

export default LoginForm;
```

## 注意事项

1. **公钥缓存**：建议将公钥缓存到 localStorage，避免每次登录都请求
2. **HTTPS**：生产环境必须使用 HTTPS，防止中间人攻击
3. **错误处理**：需要处理网络异常、解密失败等情况
4. **密码强度**：前端可以进行简单的密码强度校验
5. **Token 存储**：登录成功后，将 Token 存储在 localStorage 或 sessionStorage

## 测试接口

可以使用以下接口测试 RSA 加密解密：

```bash
# 测试 RSA 加密解密
curl http://localhost:8080/test/rsa
```

返回示例：
```json
{
  "code": 200,
  "data": {
    "original": "admin123",
    "encrypted": "xxx...",
    "decrypted": "admin123",
    "matches": true
  }
}
```
