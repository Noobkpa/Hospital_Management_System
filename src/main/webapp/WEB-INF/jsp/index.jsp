<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <title>主页 - 门诊挂号系统</title>
    <style>
        :root {
            --nav-bg: #0f172a;
            --nav-text: #f8fafc;
            --accent: #38bdf8;
            --body: #f1f5f9;
            --card: #ffffff;
            --text: #0f172a;
            --muted: #64748b;
        }
        * { box-sizing: border-box; }
        body { margin: 0; font-family: "Segoe UI", "PingFang SC", "Microsoft YaHei", sans-serif; background: var(--body); color: var(--text); min-height: 100vh; }
        .topnav {
            background: var(--nav-bg);
            color: var(--nav-text);
            padding: 0 28px;
            height: 56px;
            display: flex;
            align-items: center;
            justify-content: space-between;
            box-shadow: 0 4px 20px rgba(0,0,0,0.25);
        }
        .brand { font-weight: 700; letter-spacing: 0.02em; font-size: 1.05rem; }
        .brand span { color: var(--accent); }
        .user-area { display: flex; align-items: center; gap: 16px; font-size: 0.92rem; }
        .user-area strong { color: var(--accent); font-weight: 600; }
        .btn-logout {
            display: inline-block;
            padding: 8px 16px;
            border-radius: 8px;
            background: #ef4444;
            color: #fff !important;
            text-decoration: none;
            font-weight: 600;
            font-size: 0.85rem;
            transition: background 0.2s, transform 0.15s;
        }
        .btn-logout:hover { background: #dc2626; transform: translateY(-1px); }
        .btn-nav {
            display: inline-block;
            padding: 8px 16px;
            border-radius: 8px;
            background: #0ea5e9;
            color: #fff !important;
            text-decoration: none;
            font-weight: 600;
            font-size: 0.85rem;
            margin-right: 8px;
        }
        .btn-nav:hover { background: #0284c7; }
        .btn-nav-doc {
            display: inline-block;
            padding: 8px 16px;
            border-radius: 8px;
            background: #6366f1;
            color: #fff !important;
            text-decoration: none;
            font-weight: 600;
            font-size: 0.85rem;
            margin-right: 8px;
        }
        .btn-nav-doc:hover { background: #4f46e5; }
        main { max-width: 960px; margin: 40px auto; padding: 0 24px; }
        .hero {
            background: var(--card);
            border-radius: 16px;
            padding: 36px 32px;
            box-shadow: 0 10px 40px rgba(15, 23, 42, 0.08);
            border: 1px solid #e2e8f0;
        }
        .hero h2 { margin: 0 0 12px; font-size: 1.35rem; }
        .hero p { margin: 0; color: var(--muted); line-height: 1.7; }
        .badge {
            display: inline-block;
            margin-top: 16px;
            padding: 6px 12px;
            border-radius: 999px;
            font-size: 0.78rem;
            font-weight: 600;
            background: #e0f2fe;
            color: #0369a1;
        }
    </style>
</head>
<body>
<nav class="topnav">
    <div class="brand">门诊挂号 <span>系统</span></div>
    <div class="user-area">
        <span>当前用户：<strong><c:out value="${sessionScope.username}"/></strong></span>
        <span>身份：<strong>
            <c:choose>
                <c:when test="${sessionScope.role == 'doctor'}">医生</c:when>
                <c:otherwise>病人</c:otherwise>
            </c:choose>
        </strong></span>
        <c:if test="${not empty sessionScope.displayName}">
            <span>（<c:out value="${sessionScope.displayName}"/>）</span>
        </c:if>
        <c:if test="${sessionScope.role == 'patient'}">
            <a class="btn-nav" href="${pageContext.request.contextPath}/patient/dashboard">病人挂号</a>
        </c:if>
        <c:if test="${sessionScope.role == 'doctor'}">
            <a class="btn-nav-doc" href="${pageContext.request.contextPath}/doctor/dashboard">医生工作台</a>
            <a class="btn-nav-doc" href="${pageContext.request.contextPath}/doctor/department">维护科室</a>
        </c:if>
        <a class="btn-logout" href="${pageContext.request.contextPath}/logout">退出登录</a>
    </div>
</nav>

<main>
    <section class="hero">
        <h2>欢迎进入系统</h2>
        <p>您已通过身份验证。病人请点击「病人挂号」；医生请点击「医生工作台」查看本科室挂号记录，或通过「维护科室」修改本人所属科室的名称、位置与电话。</p>
        <span class="badge">Session：username = ${sessionScope.username} &nbsp;|&nbsp; role = ${sessionScope.role}</span>
    </section>
</main>
</body>
</html>
