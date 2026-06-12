# 门诊挂号系统（DAO + Servlet/JSP）

## 如何打开与运行项目

### 1. 环境准备
- **JDK**：8 或以上（与 `pom.xml` 中 `maven.compiler.source/target` 一致即可）。
- **Maven**：3.6+，命令行可执行 `mvn -v`。
- **MySQL**：5.7 / 8.0，服务已启动，能使用客户端或图形工具执行 SQL。

### 2. 用 IDE 打开项目
1. 启动 **IntelliJ IDEA** 或 **Eclipse** 等 IDE。  
2. 选择 **打开/Open**（不要只打开单个 `.java` 文件）。  
3. 选中 **项目根目录**（该目录下必须有 `pom.xml`），确认打开。  
4. IDE 识别为 **Maven 项目** 后，等待依赖下载完成；若未自动导入，在 IDEA 中可右键 `pom.xml` → **Add as Maven Project**。

### 3. 初始化数据库
1. 在 MySQL 中执行 **`sql/hospital_registration.sql`**（建库、建表、种子数据）。  
2. 若你已有旧库且缺登录字段，先执行 **`sql/upgrade_login_fields.sql`**，或删库后重新执行主脚本。  
3. 若旧库中 **`registration_record.period`** 仍为 **`AM`/`PM`** 短码，需执行 **`sql/upgrade_period_time_range.sql`**，将列扩为 `VARCHAR(50)` 并迁移为 **`08:00-12:00` / `14:00-17:30`**（新装全量脚本已直接使用时间档，可跳过）。  
4. 打开 **`src/main/java/com/hospital/utils/DBUtil.java`**，将 `URL`、`USER`、`PASSWORD` 改成与你本机 MySQL 一致（库名默认 `hospital_registration_HHB`）。

### 4. 运行 Web 应用（任选一种）

在项目根目录（`pom.xml` 所在目录）执行下方命令。

**方式 A：Maven + Jetty（推荐本地调试）**

```bash
mvn clean jetty:run
```

启动成功后浏览器访问：  
**http://localhost:8080/hospital-registration/login.jsp**

停止：在运行该命令的终端按 **Ctrl+C**。

**方式 B：打包部署到 Tomcat**

```bash
mvn clean package
```

将 **`target/hospital-registration.war`** 复制到 Tomcat 的 **`webapps`**，启动 Tomcat，同样访问：  
**http://localhost:8080/hospital-registration/login.jsp**  
（端口以你 Tomcat `server.xml` 为准，默认 8080。）

### 5. 验证
- 使用 **种子账号**（见下文「种子测试账号」）登录；病人进入挂号相关页，医生进入本科室记录页。  
- 若登录失败或页面报数据库错误，检查 MySQL 是否运行、`DBUtil` 是否与库名/账号一致、SQL 是否已完整执行。

---

## 项目说明
- **DAO 层**：Java + JDBC + MySQL，`com.hospital.dao` 分层。
- **Web 层**：Servlet + JSP + Session 登录/注册（`packaging` 为 `war`）。
- **口令**：使用 BCrypt（`jbcrypt`）存 `password_hash` 列；实体中 `password` 为明文仅用于表单/注册过程。

## 包结构
- `com.hospital.entity`：实体
- `com.hospital.dao` / `com.hospital.dao.impl`：DAO
- `com.hospital.utils`：`DBUtil`
- `com.hospital.util`：`PasswordUtil`（BCrypt）
- `com.hospital.servlet`：`LoginServlet`、`RegisterServlet`、`LogoutServlet`、`IndexServlet`、`PatientDashboardServlet`、`SubmitRegistrationServlet`、`DoctorDashboardServlet`、`DoctorDepartmentServlet`（医生维护本科室信息）
- `com.hospital.service`：`RegistrationFeeCalculator`（按时段计算挂号费）
- `com.hospital.dto`：`PatientRegistrationRow`（病人挂号列表展示）
- `com.hospital.filter`：`CharacterEncodingFilter`（UTF-8）
- `com.hospital.test`：控制台测试 `RegistrationSystemTest`
- `src/main/webapp`：JSP、静态资源、`WEB-INF/web.xml`

## 数据库
具体步骤见上文 **「3. 初始化数据库」**；脚本含 `username`、`password_hash` 等登录字段。

## 种子测试账号（与 SQL 中一致）
默认明文密码均为 **`password`**（BCrypt 哈希已写入库）。
- 医生：`doctor_zhangming` / `doctor_lina` / `doctor_wangqiang`
- 病人：`patient_zhaoyi` / `patient_qianer` / `patient_sunsan`

## 控制台实验（原 DAO 测试）
在项目根目录执行：

```bash
mvn clean compile exec:java -Dexec.mainClass=com.hospital.test.RegistrationSystemTest
```

或在 IDE 中运行 `RegistrationSystemTest`。

## Web 访问说明（与上文 Tomcat/Jetty 一致）
- 登录页：`http://localhost:8080/hospital-registration/login.jsp`
- 病人登录成功 → **`/hospital-registration/patient/dashboard`**；医生 → **`/hospital-registration/doctor/dashboard`**（本科室挂号记录 + 筛选）。
- 挂号费规则见 **`RegistrationFeeCalculator`**：上午档 **08:00–12:00** = 医生基础 `reg_fee`；下午档 **14:00–17:30** = 基础费 × 0.8（库中 `period` 存具体时间档；旧数据 `AM`/`PM` 仍兼容）。

## 实验六附加功能配置

### 1. 数据库升级
在已有数据库上执行：

```sql
source sql/upgrade_lab6_addons.sql;
```

该脚本会为 `doctor` 增加 `email` 字段，并创建 `payment_order` 支付订单表。医生邮箱请按真实实验邮箱修改。

### 2. 邮件通知环境变量
病人支付成功并生成挂号记录后，系统会向该科室下配置了邮箱的医生发送通知。真实发送需要配置：

```bash
MAIL_SMTP_HOST=smtp.example.com
MAIL_SMTP_PORT=587
MAIL_USERNAME=your_account@example.com
MAIL_PASSWORD=your_smtp_auth_code
MAIL_FROM=your_account@example.com
```

如果未配置 SMTP，挂号仍会成功，系统只在控制台输出跳过邮件的提示。

### 3. 支付宝开放平台沙箱配置
请本人登录 [支付宝开放平台](https://open.alipay.com/) 注册开发者身份，并在沙箱环境中获取应用信息。需要配置：

```bash
ALIPAY_APP_ID=你的沙箱appid
ALIPAY_PRIVATE_KEY=应用私钥
ALIPAY_PUBLIC_KEY=支付宝公钥
ALIPAY_GATEWAY_URL=https://openapi-sandbox.dl.alipaydev.com/gateway.do
ALIPAY_RETURN_URL=http://localhost:8080/hospital-registration/pay/alipay/return
ALIPAY_NOTIFY_URL=http://可公网访问的地址/hospital-registration/pay/alipay/notify
```

本地浏览器跳转可使用 `RETURN_URL`；支付宝异步通知 `NOTIFY_URL` 必须能被支付宝服务器访问，本地调试可使用内网穿透工具。

### 4. 医生导出 Excel
医生工作台筛选后点击“导出 Excel”，会按当前筛选条件下载 `registration-report-yyyyMMddHHmmss.xlsx`。

## 实验点覆盖
- DAO 分层、JDBC CRUD
- 挂号业务与多维度查询（控制台）
- Servlet 登录/注册/注销、Session 存 `username` 与 `role`
- JSP 导航栏展示当前登录用户名
