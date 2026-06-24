<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <title>医生工作台 - 门诊挂号系统</title>
    <style>
        :root {
            --bg: #eef2f7;
            --nav: #1e293b;
            --accent: #6366f1;
            --accent2: #818cf8;
            --card: #ffffff;
            --border: #e2e8f0;
            --text: #0f172a;
            --muted: #64748b;
            --row-alt: #f8fafc;
            --radius: 14px;
            --shadow: 0 14px 40px rgba(15, 23, 42, 0.08);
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
        .topnav .brand { font-weight: 800; font-size: 1.05rem; letter-spacing: 0.03em; }
        .topnav .brand span { color: var(--accent2); }
        .topnav .meta { font-size: 0.88rem; opacity: 0.95; }
        .topnav a {
            color: #e0e7ff;
            text-decoration: none;
            margin-left: 16px;
            font-size: 0.88rem;
            font-weight: 500;
        }
        .topnav a:hover { color: #fff; text-decoration: underline; }
        .wrap { max-width: 1200px; margin: 26px auto 48px; padding: 0 22px; }
        .search-panel {
            background: var(--card);
            border-radius: var(--radius);
            box-shadow: var(--shadow);
            border: 1px solid var(--border);
            padding: 22px 24px 24px;
            margin-bottom: 22px;
        }
        .search-panel h2 {
            margin: 0 0 6px;
            font-size: 1.12rem;
            font-weight: 700;
        }
        .search-panel .hint { margin: 0 0 18px; font-size: 0.85rem; color: var(--muted); }
        .search-grid {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 16px 18px;
            align-items: end;
        }
        .search-actions {
            grid-column: 1 / -1;
            display: flex;
            align-items: center;
            gap: 10px;
            flex-wrap: wrap;
            padding-top: 4px;
        }
        @media (max-width: 900px) {
            .search-grid { grid-template-columns: 1fr 1fr; }
        }
        @media (max-width: 520px) {
            .search-grid { grid-template-columns: 1fr; }
        }
        .field label {
            display: block;
            font-size: 0.78rem;
            font-weight: 700;
            color: #475569;
            margin-bottom: 6px;
            letter-spacing: 0.02em;
        }
        .field input, .field select {
            width: 100%;
            padding: 11px 12px;
            border: 1px solid var(--border);
            border-radius: 10px;
            font-size: 0.95rem;
            transition: border-color 0.2s, box-shadow 0.2s;
            background: #fff;
        }
        .field input:focus, .field select:focus {
            outline: none;
            border-color: var(--accent);
            box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.18);
        }
        .btn-search {
            padding: 11px 26px;
            border: none;
            border-radius: 10px;
            background: linear-gradient(135deg, var(--accent), #4f46e5);
            color: #fff;
            font-weight: 700;
            font-size: 0.92rem;
            cursor: pointer;
            box-shadow: 0 8px 22px rgba(79, 70, 229, 0.35);
            height: 42px;
            white-space: nowrap;
        }
        .btn-search:hover { filter: brightness(1.06); transform: translateY(-1px); }
        .btn-reset {
            display: inline-block;
            margin-left: 10px;
            padding: 11px 18px;
            border-radius: 10px;
            border: 1px solid var(--border);
            background: #fff;
            color: #475569;
            font-size: 0.88rem;
            text-decoration: none;
            font-weight: 600;
            height: 42px;
            line-height: 18px;
        }
        .btn-reset:hover { background: #f1f5f9; }
        .table-panel {
            background: var(--card);
            border-radius: var(--radius);
            box-shadow: var(--shadow);
            border: 1px solid var(--border);
            overflow: hidden;
        }
        .table-panel .hd {
            padding: 16px 22px;
            border-bottom: 1px solid var(--border);
            font-weight: 700;
            font-size: 1.02rem;
            background: linear-gradient(180deg, #fafafa 0%, #fff 100%);
        }
        table.grid {
            width: 100%;
            border-collapse: collapse;
            font-size: 0.9rem;
        }
        table.grid thead th {
            text-align: left;
            padding: 12px 16px;
            background: #f1f5f9;
            color: #475569;
            font-weight: 700;
            border-bottom: 2px solid #e2e8f0;
        }
        table.grid tbody td {
            padding: 11px 16px;
            border-bottom: 1px solid #f1f5f9;
        }
        table.grid tbody tr:nth-child(even) { background: var(--row-alt); }
        table.grid tbody tr:hover { background: #eef2ff; }
        .empty {
            padding: 40px 22px;
            text-align: center;
            color: var(--muted);
            font-size: 0.95rem;
        }
        .badge-am { background: #dbeafe; color: #1d4ed8; padding: 2px 8px; border-radius: 6px; font-size: 0.75rem; font-weight: 700; }
        .badge-pm { background: #fef3c7; color: #b45309; padding: 2px 8px; border-radius: 6px; font-size: 0.75rem; font-weight: 700; }
    </style>
</head>
<body>
<nav class="topnav">
    <div>
        <span class="brand">医生工作台 <span>· 本科室挂号</span></span>
        <span class="meta">｜ <c:out value="${sessionScope.displayName}"/>（<c:out value="${sessionScope.username}"/>）｜ 科室：<strong><c:out value="${deptName}"/></strong>（ID=<c:out value="${deptId}"/>）</span>
    </div>
    <div>
        <a href="${pageContext.request.contextPath}/doctor/department">维护科室信息</a>
        <a href="${pageContext.request.contextPath}/index">返回主页</a>
        <a href="${pageContext.request.contextPath}/logout">退出登录</a>
    </div>
</nav>

<div class="wrap">
    <c:if test="${param.err == 'dept'}">
        <div class="search-panel" style="margin-bottom:16px;padding:14px 18px;background:#fef2f2;border-color:#fecaca;color:#b91c1c;font-size:0.92rem;">
            科室数据异常，无法加载维护页，请稍后再试或联系管理员。
        </div>
    </c:if>
    <section class="search-panel">
        <h2>筛选条件</h2>
        <p class="hint">默认展示<strong>本科室全部</strong>挂号记录。以下均为可选条件，可组合使用；挂号单号、病人姓名、医生姓名为<strong>模糊</strong>匹配；就诊时段与状态为<strong>精确</strong>匹配（时段同时兼容库内仍为 AM/PM 的旧数据）。筛选使用 POST，避免中文在 GET 链接里乱码。</p>
        <form class="search-grid" action="${pageContext.request.contextPath}/doctor/dashboard" method="post" accept-charset="UTF-8">
            <div class="field">
                <label for="visitDate">就诊日期</label>
                <input type="date" id="visitDate" name="visitDate" value="<c:out value='${visitDateParam}'/>"/>
            </div>
            <div class="field">
                <label for="patientName">病人姓名</label>
                <input type="text" id="patientName" name="patientName" placeholder="模糊查询" value="<c:out value='${patientNameParam}'/>"/>
            </div>
            <div class="field">
                <label for="registrationNo">挂号单号</label>
                <input type="text" id="registrationNo" name="registrationNo" placeholder="模糊查询" value="<c:out value='${registrationNoParam}'/>"/>
            </div>
            <div class="field">
                <label for="doctorName">医生姓名</label>
                <input type="text" id="doctorName" name="doctorName" placeholder="本科室内医生，模糊" value="<c:out value='${doctorNameParam}'/>"/>
            </div>
            <div class="field">
                <label for="period">就诊时段</label>
                <select id="period" name="period">
                    <option value="" <c:if test="${empty periodParam}">selected</c:if>>全部</option>
                    <option value="08:00-12:00" <c:if test="${periodParam == '08:00-12:00'}">selected</c:if>>上午 08:00–12:00</option>
                    <option value="14:00-17:30" <c:if test="${periodParam == '14:00-17:30'}">selected</c:if>>下午 14:00–17:30</option>
                </select>
            </div>
            <div class="field">
                <label for="status">状态</label>
                <select id="status" name="status">
                    <option value="" <c:if test="${empty statusParam}">selected</c:if>>全部</option>
                    <option value="REGISTERED" <c:if test="${statusParam == 'REGISTERED'}">selected</c:if>>已挂号 REGISTERED</option>
                </select>
            </div>
            <div class="search-actions">
                <button type="submit" class="btn-search">查询 / 筛选</button>
                <button type="submit" class="btn-reset" formaction="${pageContext.request.contextPath}/doctor/export" formmethod="post">导出 Excel</button>
                <a class="btn-reset" href="${pageContext.request.contextPath}/doctor/dashboard">重置</a>
            </div>
        </form>
    </section>

    <section class="table-panel">
        <div class="hd">挂号记录列表（共 <c:out value="${rowCount}"/> 条）</div>
        <c:choose>
            <c:when test="${empty registrationRows}">
                <div class="empty">暂无符合条件的挂号记录。</div>
            </c:when>
            <c:otherwise>
                <table class="grid">
                    <thead>
                    <tr>
                        <th>挂号单号</th>
                        <th>病人姓名</th>
                        <th>医生姓名</th>
                        <th>就诊日期</th>
                        <th>时段</th>
                        <th>实收费用(元)</th>
                        <th>状态</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="row" items="${registrationRows}">
                        <tr>
                            <td><c:out value="${row.registrationNo}"/></td>
                            <td><c:out value="${row.patientName}"/></td>
                            <td><c:out value="${row.doctorName}"/></td>
                            <td><c:out value="${row.visitDate}"/></td>
                            <td>
                                <c:choose>
                                    <c:when test="${row.period == '14:00-17:30' || row.period == 'PM' || fn:startsWith(row.period, '14:')}">
                                        <span class="badge-pm"><c:out value="${row.period}"/></span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge-am"><c:out value="${row.period}"/></span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td><c:out value="${row.sourceFee}"/></td>
                            <td><c:out value="${row.status}"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </section>
</div>
</body>
</html>
