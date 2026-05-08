<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <title>用户登录 - 门诊挂号系统</title>
    <style>
        :root {
            --bg: linear-gradient(135deg, #1e3a5f 0%, #2d5a87 50%, #3d7ab5 100%);
            --card: #ffffff;
            --primary: #2563eb;
            --primary-hover: #1d4ed8;
            --text: #1e293b;
            --muted: #64748b;
            --danger: #dc2626;
            --success: #059669;
            --radius: 12px;
            --shadow: 0 20px 50px rgba(0, 0, 0, 0.15);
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
            max-width: 420px;
            background: var(--card);
            border-radius: var(--radius);
            box-shadow: var(--shadow);
            padding: 40px 36px;
        }
        h1 {
            margin: 0 0 8px;
            font-size: 1.5rem;
            color: var(--text);
            font-weight: 700;
        }
        .subtitle { color: var(--muted); font-size: 0.9rem; margin-bottom: 28px; }
        label { display: block; font-size: 0.85rem; font-weight: 600; color: var(--text); margin-bottom: 6px; }
        input[type="text"], input[type="password"] {
            width: 100%;
            padding: 12px 14px;
            border: 1px solid #e2e8f0;
            border-radius: 8px;
            font-size: 1rem;
            margin-bottom: 18px;
            transition: border-color 0.2s, box-shadow 0.2s;
        }
        input:focus {
            outline: none;
            border-color: var(--primary);
            box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.15);
        }
        .role-group {
            display: flex;
            gap: 20px;
            margin-bottom: 22px;
            flex-wrap: wrap;
        }
        .role-option {
            display: flex;
            align-items: center;
            gap: 8px;
            cursor: pointer;
            font-size: 0.95rem;
            color: var(--text);
        }
        .role-option input { width: auto; margin: 0; accent-color: var(--primary); }
        button[type="submit"] {
            width: 100%;
            padding: 14px;
            border: none;
            border-radius: 8px;
            background: var(--primary);
            color: #fff;
            font-size: 1rem;
            font-weight: 600;
            cursor: pointer;
            transition: background 0.2s;
        }
        button[type="submit"]:hover { background: var(--primary-hover); }
        .links {
            margin-top: 20px;
            text-align: center;
            font-size: 0.9rem;
            color: var(--muted);
        }
        .links a { color: var(--primary); text-decoration: none; font-weight: 600; }
        .links a:hover { text-decoration: underline; }
        .alert {
            padding: 12px 14px;
            border-radius: 8px;
            margin-bottom: 18px;
            font-size: 0.9rem;
        }
        .alert-error { background: #fef2f2; color: var(--danger); border: 1px solid #fecaca; }
        .alert-success { background: #ecfdf5; color: var(--success); border: 1px solid #a7f3d0; }
    </style>
</head>
<body>
<div class="card">
    <h1>门诊挂号系统</h1>
    <p class="subtitle">请使用医生或病人账号登录</p>

    <c:if test="${not empty error}">
        <div class="alert alert-error">${error}</div>
    </c:if>
    <c:if test="${param.msg == 'registered'}">
        <div class="alert alert-success">注册成功，请登录。</div>
    </c:if>

    <form action="${pageContext.request.contextPath}/login" method="post">
        <label for="username">用户名</label>
        <input type="text" id="username" name="username" value="${param.username}" placeholder="请输入用户名" autocomplete="username" required/>

        <label for="password">密码</label>
        <input type="password" id="password" name="password" placeholder="请输入密码" autocomplete="current-password" required/>

        <label>身份</label>
        <div class="role-group">
            <label class="role-option">
                <input type="radio" name="role" value="patient" checked/> 病人
            </label>
            <label class="role-option">
                <input type="radio" name="role" value="doctor"/> 医生
            </label>
        </div>

        <button type="submit">登 录</button>
    </form>

    <div class="links">
        还没有账号？<a href="${pageContext.request.contextPath}/register">病人注册</a>
    </div>
</div>
</body>
</html>
