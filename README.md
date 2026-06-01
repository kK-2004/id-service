# ID Service

第一版实现范围：

- Spring Boot 管理端与 SDK API
- 号段模式发号
- 管理后台静态页面，访问后端端口即可使用
- Java SDK
- SDK HMAC-SHA256 鉴权
- 接入 `kk-common` 的统一响应、异常处理和 Web 请求上下文

## kk-common 依赖

项目已按 `kk-common` 文档加入 GitHub Packages 仓库与依赖：

```xml
    <dependency>
        <groupId>com.kK-2004</groupId>
        <artifactId>kk-common</artifactId>
        <version>0.1.1</version>
    </dependency>
```

项目 POM 中已经配置仓库地址；本机 Maven `~/.m2/settings.xml` 只需要为同一个 `id=github` 配置 GitHub Packages 读取凭证。

## 启动后端

```bash
mvn -pl server spring-boot:run
```

打开：

```text
http://localhost:8080
```

默认管理 Token：

```text
dev-admin-token
```

## 管理流程

1. 创建项目。
2. 创建号段配置，例如 `bizTag=order`、`initialValue=0`、`step=1000`。
3. 创建 SDK 凭证，`appSecret` 只返回一次。
4. 业务项目使用 Java SDK 调用。

## Java SDK 示例

```java
IdClient client = IdClient.builder()
    .endpoint("http://localhost:8080")
    .projectCode("order-service")
    .appKey("ak_xxx")
    .appSecret("sk_xxx")
    .build();

long id = client.nextId("order");
List<Long> ids = client.nextIds("order", 100);
```

## HMAC 签名规则

SDK 请求头：

```text
X-App-Key
X-Timestamp
X-Nonce
X-Signature
```

签名原文：

```text
HTTP_METHOD + "\n" +
REQUEST_PATH + "\n" +
TIMESTAMP + "\n" +
NONCE + "\n" +
BODY
```

签名算法：

```text
HMAC_SHA256(appSecret, canonicalString)
```

服务端会校验时间窗口、nonce 防重放、签名和项目权限。

## 前端构建

前端源码在 `frontend`，构建产物输出到 `server/src/main/resources/static`。

```bash
cd frontend
pnpm install
pnpm build
```
