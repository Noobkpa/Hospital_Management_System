<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <title>维护科室信息 - 门诊挂号系统</title>
    <style>
        :root {
            --bg: #eef2f7;
            --nav: #1e293b;
            --accent: #6366f1;
            --card: #ffffff;
            --border: #e2e8f0;
            --text: #0f172a;
            --muted: #64748b;
            --radius: 14px;
            --shadow: 0 14px 40px rgba(15, 23, 42, 0.08);
            --ok: #059669;
            --err: #dc2626;
        }
        * { box-sizing: border-box; }
        body {
            margin: 0;
            font-family: "Segoe UI", "PingFang SC", "Microsoft YaHei", sans-serif;
            background: var(--bg);
            color: var(--text);
            min-height: 100vh;
        }
        .topnav {
            background: linear-gradient(95deg, #1e293b 0%, #334155 55%, #475569 100%);
            color: #f8fafc;
            padding: 0 28px;
            min-height: 56px;
            display: flex;
            align-items: center;
            justify-content: space-between;
            flex-wrap: wrap;
            gap: 12px;
            box-shadow: 0 4px 24px rgba(0,0,0,0.2);
        }
        .topnav .brand { font-weight: 800; font-size: 1.05rem; }
        .topnav .brand span { color: #a5b4fc; }
        .topnav .meta { font-size: 0.88rem; opacity: 0.95; }
        .topnav a {
            color: #e0e7ff;
            text-decoration: none;
            margin-left: 14px;
            font-size: 0.88rem;
            font-weight: 500;
        }
        .topnav a:hover { color: #fff; text-decoration: underline; }
        .wrap { max-width: 640px; margin: 28px auto 48px; padding: 0 22px; }
        .panel {
            background: var(--card);
            border-radius: var(--radius);
            box-shadow: var(--shadow);
            border: 1px solid var(--border);
            overflow: hidden;
        }
        .panel-hd {
            padding: 18px 22px;
            border-bottom: 1px solid var(--border);
            font-weight: 700;
            font-size: 1.08rem;
            background: linear-gradient(180deg, #fafafa 0%, #fff 100%);
        }
        .panel-hd .sub { font-weight: 500; font-size: 0.85rem; color: var(--muted); margin-top: 6px; }
        .panel-bd { padding: 22px 22px 28px; }
        .flash {
            margin-bottom: 18px;
            padding: 12px 14px;
            border-radius: 10px;
            font-size: 0.9rem;
        }
        .flash-ok { background: #ecfdf5; color: var(--ok); border: 1px solid #a7f3d0; }
        .flash-err { background: #fef2f2; color: var(--err); border: 1px solid #fecaca; }
        .form-row { margin-bottom: 16px; }
        .form-row label {
            display: block;
            font-size: 0.82rem;
            font-weight: 600;
            color: #334155;
            margin-bottom: 6px;
        }
        .form-row input {
            width: 100%;
            padding: 11px 12px;
            border: 1px solid var(--border);
            border-radius: 10px;
            font-size: 0.95rem;
        }
        .form-row input:focus {
            outline: none;
            border-color: var(--accent);
            box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.18);
        }
        .hint { font-size: 0.8rem; color: var(--muted); margin-top: 4px; }
        button.submit {
            width: 100%;
            margin-top: 8px;
            padding: 13px;
            border: none;
            border-radius: 10px;
            background: linear-gradient(135deg, var(--accent), #4f46e5);
            color: #fff;
            font-size: 1rem;
            font-weight: 700;
            cursor: pointer;
        }
        button.submit:hover { filter: brightness(1.05); }
    </style>
</head>
<body>
<nav class="topnav">
    <div>
        <span class="brand">维护科室 <span>· 本科室</span></span>
        <span class="meta">｜ <c:out value="${sessionScope.displayName}"/>（<c:out value="${sessionScope.username}"/>）</span>
    </div>
    <div>
        <a href="${pageContext.request.contextPath}/doctor/dashboard">返回工作台</a>
        <a href="${pageContext.request.contextPath}/index">主页</a>
        <a href="${pageContext.request.contextPath}/logout">退出</a>
    </div>
</nav>

<div class="wrap">
    <section class="panel">
        <div class="panel-hd">
            编辑科室信息
            <div class="sub">科室由系统预置；您仅能修改<strong>本人所属科室</strong>的名称、位置与联系电话（科室 ID 不可改）。</div>
        </div>
        <div class="panel-bd">
            <c:if test="${param.ok == '1'}">
                <div class="flash flash-ok">保存成功，信息已更新。</div>
            </c:if>
            <c:choose>
                <c:when test="${param.err == 'name'}">
                    <div class="flash flash-err">科室名称不能为空。</div>
                </c:when>
                <c:when test="${param.err == 'len'}">
                    <div class="flash flash-err">输入过长，请缩短后重试（名称≤50 字，位置≤100 字，电话≤20 字）。</div>
                </c:when>
                <c:when test="${param.err == 'duplicate'}">
                    <div class="flash flash-err">科室名称与其他科室重复，请更换名称。</div>
                </c:when>
                <c:when test="${param.err == 'save'}">
                    <div class="flash flash-err">保存失败，请稍后重试。</div>
                </c:when>
            </c:choose>

            <c:if test="${not empty department}">
                <form action="${pageContext.request.contextPath}/doctor/department" method="post">
                    <div class="form-row">
                        <label for="deptName">科室名称</label>
                        <input type="text" id="deptName" name="deptName" required maxlength="50"
                               value="<c:out value='${department.deptName}'/>"/>
                        <p class="hint">须全局唯一，不能与别的科室重名。</p>
                    </div>
                    <div class="form-row">
                        <label for="location">科室位置</label>
                        <input type="text" id="location" name="location" maxlength="100"
                               placeholder="如：门诊楼 2F"
                               value="<c:out value='${department.location}'/>"/>
                    </div>
                    <div class="form-row">
                        <label for="phone">科室电话</label>
                        <input type="text" id="phone" name="phone" maxlength="20"
                               placeholder="如：010-8001001"
                               value="<c:out value='${department.phone}'/>"/>
                    </div>
                    <button type="submit" class="submit">保存修改</button>
                </form>
            </c:if>
        </div>
    </section>
</div>
</body>
</html>
