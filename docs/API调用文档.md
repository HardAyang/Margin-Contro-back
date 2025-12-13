# 额度管理系统对外API调用文档

## 目录
- [接口概述](#接口概述)
- [安全机制](#安全机制)
- [1. 查询余额接口](#1-查询余额接口)
- [2. 同步使用量接口](#2-同步使用量接口)
- [签名生成算法](#签名生成算法)
- [调用示例](#调用示例)
- [错误码说明](#错误码说明)
- [注意事项](#注意事项)

## 接口概述

额度管理系统提供两个对外API接口，用于第三方系统集成：

1. **查询余额接口** - 获取指定单位的当前余额
2. **同步使用量接口** - 扣除指定单位的使用量

这两个接口均采用严格的安全验证机制，包括签名验证、时间戳验证、防重放攻击等。

**基础信息：**
- 基础URL: `http://localhost:8080/public`
- 数据格式: JSON
- 字符编码: UTF-8

## 安全机制

### 1. 签名验证
所有请求必须包含有效的签名，用于验证请求的完整性和合法性。

### 2. 时间戳验证
请求中的时间戳用于防止重放攻击，时间戳有时效性限制。

### 3. Nonce防重放
每个请求需要包含唯一的随机字符串（nonce），5分钟内不能重复使用。

### 4. 响应加密
所有响应数据经过AES加密，保护数据传输安全。

### 5. 单位状态验证
只有存在且处于启用状态的单位才能调用API。

## 1. 查询余额接口

### 接口信息
- **URL**: `GET /public/balance`
- **描述**: 查询指定单位的当前余额
- **方法**: GET

### 请求参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orgKey | String | 是 | 单位Key，通过管理系统创建单位获得 |
| timestamp | Long | 是 | 当前时间戳（毫秒），用于防重放攻击 |
| nonce | String | 是 | 随机字符串（建议16-32位），用于防重放攻击 |
| signature | String | 是 | 32位MD5签名字符串（大写） |

### 请求示例

```http
GET http://localhost:8080/public/balance?orgKey=KEY123456&timestamp=1703123456789&nonce=abc123def456&signature=8A1B2C3D4E5F6G7H8I9J0K1L2M3N4O5P
```

### 响应格式

**成功响应:**
```json
{
  "code": 200,
  "data": "AES加密后的数据字符串",
  "timestamp": 1703123456789
}
```

**解密后的data内容:**
```json
{
  "orgKey": "KEY123456",
  "balance": 1000,
  "timestamp": 1703123456789
}
```

**失败响应:**
```json
{
  "code": 400,
  "message": "错误信息",
  "timestamp": 1703123456789
}
```

## 2. 同步使用量接口

### 接口信息
- **URL**: `POST /public/sync-usage`
- **描述**: 同步使用量并扣除相应余额
- **方法**: POST
- **Content-Type**: application/json

### 请求参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orgKey | String | 是 | 单位Key |
| usage | Integer | 是 | 使用量（要扣除的数量，必须为正整数） |
| timestamp | Long | 是 | 当前时间戳（毫秒） |
| nonce | String | 是 | 随机字符串（建议16-32位） |
| signature | String | 是 | 32位MD5签名字符串（大写） |

### 请求示例

```http
POST http://localhost:8080/public/sync-usage
Content-Type: application/json

{
  "orgKey": "KEY123456",
  "usage": 100,
  "timestamp": 1703123456789,
  "nonce": "def456abc789",
  "signature": "9A8B7C6D5E4F3G2H1I0J9K8L7M6N5O4P"
}
```

### 响应格式

**成功响应:**
```json
{
  "code": 200,
  "message": "success",
  "data": "AES加密后的数据字符串",
  "timestamp": 1703123456789
}
```

**解密后的data内容:**
```json
{
  "orgKey": "KEY123456",
  "oldBalance": 1000,
  "newBalance": 900,
  "usage": 100,
  "timestamp": 1703123456789
}
```

**失败响应:**
```json
{
  "code": 400,
  "message": "错误信息",
  "timestamp": 1703123456789
}
```

## 签名生成算法

### 算法步骤

1. **参数准备**: 收集所有需要签名的参数
2. **参数排序**: 按参数名字母顺序排序
3. **过滤空值**: 移除值为空的参数
4. **拼接字符串**: 按`key=value&`格式拼接
5. **追加密钥**: 在字符串末尾追加签名密钥
6. **MD5加密**: 对拼接后的字符串进行MD5加密
7. **转大写**: 将结果转为大写

### 查询余额接口签名生成

**参数集合:**
```
{
  "orgKey": "KEY123456",
  "timestamp": "1703123456789",
  "nonce": "abc123def456",
  "signature": "待生成"
}
```

**排序后的参数:**
```
nonce=abc123def456&orgKey=KEY123456&timestamp=1703123456789
```

**拼接密钥后:**
```
nonce=abc123def456&orgKey=KEY123456&timestamp=1703123456789your_sign_secret
```

**最终签名:**
```
8A1B2C3D4E5F6G7H8I9J0K1L2M3N4O5P
```

### 同步使用量接口签名生成

**参数集合:**
```
{
  "orgKey": "KEY123456",
  "usage": "100",
  "timestamp": "1703123456789",
  "nonce": "def456abc789",
  "signature": "待生成"
}
```

**排序后的参数:**
```
nonce=def456abc789&orgKey=KEY123456&timestamp=1703123456789&usage=100
```

**拼接密钥后:**
```
nonce=def456abc789&orgKey=KEY123456&timestamp=1703123456789&usage=100your_sign_secret
```

**最终签名:**
```
9A8B7C6D5E4F3G2H1I0J9K8L7M6N5O4P
```

## 调用示例

### Java代码示例

```java
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.security.MessageDigest;

public class ApiClient {
    
    private static final String BASE_URL = "http://localhost:8080/public";
    private static final String SIGN_SECRET = "your_sign_secret"; // 需要替换为实际的签名密钥
    private static final String ORG_KEY = "KEY123456"; // 需要替换为实际的单位Key
    
    /**
     * 生成签名
     */
    public static String generateSignature(Map<String, String> params) {
        try {
            // 1. 过滤空值参数并排序
            TreeMap<String, String> sortedParams = new TreeMap<>();
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null && 
                    !entry.getKey().isEmpty() && !entry.getValue().isEmpty()) {
                    sortedParams.put(entry.getKey(), entry.getValue());
                }
            }
            
            // 2. 拼接参数
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, String> entry : sortedParams.entrySet()) {
                sb.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
            }
            
            // 3. 移除最后的&
            if (sb.length() > 0) {
                sb.setLength(sb.length() - 1);
            }
            
            // 4. 追加密钥
            sb.append(SIGN_SECRET);
            
            // 5. MD5加密并转大写
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(sb.toString().getBytes());
            
            StringBuilder result = new StringBuilder();
            for (byte b : digest) {
                result.append(String.format("%02X", b));
            }
            
            return result.toString();
        } catch (Exception e) {
            throw new RuntimeException("生成签名失败", e);
        }
    }
    
    /**
     * 查询余额
     */
    public static void queryBalance() {
        long timestamp = System.currentTimeMillis();
        String nonce = generateNonce();
        
        Map<String, String> params = new HashMap<>();
        params.put("orgKey", ORG_KEY);
        params.put("timestamp", String.valueOf(timestamp));
        params.put("nonce", nonce);
        
        String signature = generateSignature(params);
        params.put("signature", signature);
        
        String url = BASE_URL + "/balance?" + buildQueryString(params);
        System.out.println("查询余额URL: " + url);
        
        // 发送HTTP请求...
    }
    
    /**
     * 同步使用量
     */
    public static void syncUsage(int usage) {
        long timestamp = System.currentTimeMillis();
        String nonce = generateNonce();
        
        Map<String, String> params = new HashMap<>();
        params.put("orgKey", ORG_KEY);
        params.put("usage", String.valueOf(usage));
        params.put("timestamp", String.valueOf(timestamp));
        params.put("nonce", nonce);
        
        String signature = generateSignature(params);
        params.put("signature", signature);
        
        String jsonBody = String.format(
            "{\"orgKey\":\"%s\",\"usage\":%d,\"timestamp\":%d,\"nonce\":\"%s\",\"signature\":\"%s\"}",
            ORG_KEY, usage, timestamp, nonce, signature
        );
        
        System.out.println("同步使用量URL: " + BASE_URL + "/sync-usage");
        System.out.println("请求体: " + jsonBody);
        
        // 发送HTTP请求...
    }
    
    /**
     * 生成随机字符串
     */
    private static String generateNonce() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            sb.append(chars.charAt((int) (Math.random() * chars.length())));
        }
        return sb.toString();
    }
    
    /**
     * 构建查询字符串
     */
    private static String buildQueryString(Map<String, String> params) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (sb.length() > 0) {
                sb.append("&");
            }
            sb.append(entry.getKey()).append("=").append(entry.getValue());
        }
        return sb.toString();
    }
}
```

### curl命令示例

```bash
# 查询余额
curl -X GET "http://localhost:8080/public/balance?orgKey=KEY123456&timestamp=1703123456789&nonce=abc123def456&signature=8A1B2C3D4E5F6G7H8I9J0K1L2M3N4O5P"

# 同步使用量
curl -X POST "http://localhost:8080/public/sync-usage" \
  -H "Content-Type: application/json" \
  -d '{
    "orgKey": "KEY123456",
    "usage": 100,
    "timestamp": 1703123456789,
    "nonce": "def456abc789",
    "signature": "9A8B7C6D5E4F3G2H1I0J9K8L7M6N5O4P"
  }'
```

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 请求成功 |
| 400 | 请求参数错误或验证失败 |
| 500 | 服务器内部错误 |

### 常见错误信息

- **签名验证失败**: 签名不正确或签名算法错误
- **时间戳无效或已过期**: 时间戳超出允许范围
- **Nonce无效或重复**: nonce为空或5分钟内重复使用
- **单位不存在或已禁用**: orgKey对应的单位不存在或被禁用
- **余额不足**: 同步使用量时余额不够扣除
- **系统异常**: 服务器处理时发生异常

## 注意事项

### 1. 密钥安全
- 签名密钥和AES密钥需要妥善保管
- 不要在客户端代码中硬编码密钥
- 定期更换密钥以提高安全性

### 2. 时间戳处理
- 使用服务器时间作为时间戳基准
- 考虑网络延迟，建议时间戳允许一定误差范围
- 时间戳单位为毫秒

### 3. Nonce生成
- 使用随机算法生成nonce
- 建议长度16-32位
- 确保全局唯一性

### 4. 错误处理
- 妥善处理各种错误情况
- 记录错误日志便于排查问题
- 实现重试机制但要避免无限重试

### 5. 性能考虑
- 合理控制调用频率
- 避免短时间内大量并发请求
- 考虑实现请求缓存机制

### 6. 测试建议
- 先在测试环境验证接口调用
- 使用正确的测试数据进行测试
- 验证各种异常情况的处理

### 7. 监控告警
- 监控API调用成功率
- 设置余额不足告警
- 监控异常调用行为

## 联系支持

如果在API调用过程中遇到问题，请联系技术支持团队：

- 邮箱: support@example.com
- 电话: 400-xxx-xxxx
- 工作时间: 周一至周五 9:00-18:00

---

*本文档最后更新时间: 2024年12月*
*版本: v1.0*
