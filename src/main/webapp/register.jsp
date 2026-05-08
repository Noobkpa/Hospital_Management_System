<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <title>病人注册 - 门诊挂号系统</title>
    <style>
        :root {
            --bg: linear-gradient(135deg, #0f172a 0%, #1e3a5f 100%);
            --card: #fff;
            --primary: #0d9488;
            --primary-hover: #0f766e;
            --text: #0f172a;
            --muted: #64748b;
            --danger: #b91c1c;
            --radius: 12px;
            --shadow: 0 20px 50px rgba(0, 0, 0, 0.2);
        }
        * { box-sizing: border-box; }
        body {
            margin: 0;
            min-height: 100vh;
            font-family: "Segoe UI", "PingFang SC", "Microsoft YaHei", sans-serif;
            background: var(--bg);
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 24px;
        }
        .card {
            width: 100%;
            max-width: 480px;
            background: var(--card);
            border-radius: var(--radius);
            box-shadow: var(--shadow);
            padding: 36px 32px 40px;
        }
        h1 { margin: 0 0 6px; font-size: 1.45rem; color: var(--text); }
        .subtitle { color: var(--muted); font-size: 0.88rem; margin-bottom: 24px; }
        .grid { display: grid; grid-template-columns: 1fr 1fr; gap: 14px 16px; }
        @media (max-width: 520px) { .grid { grid-template-columns: 1fr; } }
        .full { grid-column: 1 / -1; }
        label { display: block; font-size: 0.8rem; font-weight: 600; color: var(--text); margin-bottom: 4px; }
        input, select {
            width: 100%;
            padding: 10px 12px;
            border: 1px solid #e2e8f0;
            border-radius: 8px;
            font-size: 0.95rem;
        }
        input:focus, select:focus {
            outline: none;
            border-color: var(--primary);
            box-shadow: 0 0 0 3px rgba(13, 148, 136, 0.15);
        }
        .field { margin-bottom: 4px; }
        button[type="submit"] {
            margin-top: 20px;
            width: 100%;
            padding: 13px;
            border: none;
            border-radius: 8px;
            background: var(--primary);
            color: #fff;
            font-size: 1rem;
            font-weight: 600;
            cursor: pointer;
        }
        button[type="submit"]:hover { background: var(--primary-hover); }
        .back { text-align: center; margin-top: 16px; font-size: 0.9rem; }
        .back a { color: var(--primary); text-decoration: none; font-weight: 600; }
        .alert {
            padding: 12px 14px;
            border-radius: 8px;
            margin-bottom: 16px;
            font-size: 0.9rem;
            background: #fef2f2;
            color: var(--danger);
            border: 1px solid #fecaca;
        }
    </style>
</head>
<body>
<div class="card">
    <h1>病人注册</h1>
    <p class="subtitle">填写以下信息完成注册（医生账号由院内维护）</p>

    <c:if test="${not empty error}">
        <div class="alert">${error}</div>
    </c:if>

    <form action="${pageContext.request.contextPath}/register" method="post">
        <div class="grid">
            <div class="field full">
                <label for="username">登录用户名 *</label>
                <input type="text" id="username" name="username" required placeholder="字母数字下划线"/>
            </div>
            <div class="field full">
                <label for="password">登录密码 *</label>
                <input type="password" id="password" name="password" required placeholder="不少于 6 位建议"/>
            </div>
            <div class="field full">
                <label for="patientName">真实姓名 *</label>
                <input type="text" id="patientName" name="patientName" required/>
            </div>
            <div class="field">
                <label for="gender">性别 *</label>
                <select id="gender" name="gender" required>
                    <option value="">请选择</option>
                    <option value="男">男</option>
                    <option value="女">女</option>
                </select>
            </div>
            <div class="field">
                <label for="birthday">出生日期</label>
                <input type="date" id="birthday" name="birthday"/>
            </div>
            <div class="field full">
                <label for="idCard">身份证号 *</label>
                <input type="text" id="idCard" name="idCard" required maxlength="18" placeholder="18 位"/>
            </div>
            <div class="field full">
                <label for="phone">联系电话</label>
                <input type="text" id="phone" name="phone" placeholder="选填"/>
            </div>
        </div>
        <button type="submit">注 册</button>
    </form>

    <div class="back"><a href="${pageContext.request.contextPath}/login.jsp">返回登录</a></div>
</div>
</body>
</html>
