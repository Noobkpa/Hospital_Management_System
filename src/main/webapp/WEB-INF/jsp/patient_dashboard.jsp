<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <title>病人挂号 - 门诊挂号系统</title>
    <style>
        :root {
            --bg: #f0f4f8;
            --nav: #0c4a6e;
            --nav-accent: #38bdf8;
            --card: #ffffff;
            --border: #e2e8f0;
            --text: #0f172a;
            --muted: #64748b;
            --primary: #0284c7;
            --primary-hover: #0369a1;
            --success: #059669;
            --danger: #dc2626;
            --radius: 14px;
            --shadow: 0 12px 40px rgba(15, 23, 42, 0.08);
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
            background: linear-gradient(90deg, var(--nav) 0%, #075985 100%);
            color: #f8fafc;
            padding: 0 28px;
            height: 56px;
            display: flex;
            align-items: center;
            justify-content: space-between;
            box-shadow: 0 4px 24px rgba(0,0,0,0.15);
        }
        .topnav .brand { font-weight: 700; font-size: 1.05rem; }
        .topnav .brand span { color: var(--nav-accent); }
        .topnav .meta { font-size: 0.9rem; opacity: 0.95; }
        .topnav a {
            color: #e0f2fe;
            text-decoration: none;
            margin-left: 18px;
            font-size: 0.88rem;
            font-weight: 500;
        }
        .topnav a:hover { text-decoration: underline; color: #fff; }
        .wrap { max-width: 1180px; margin: 28px auto 48px; padding: 0 22px; }
        .layout {
            display: grid;
            grid-template-columns: 1.15fr 0.85fr;
            gap: 28px;
            align-items: start;
        }
        @media (max-width: 960px) {
            .layout { grid-template-columns: 1fr; }
        }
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
            font-size: 1.05rem;
            background: linear-gradient(180deg, #f8fafc 0%, #fff 100%);
        }
        .panel-bd { padding: 0 0 12px; }
        table.data {
            width: 100%;
            border-collapse: collapse;
            font-size: 0.9rem;
        }
        table.data thead th {
            text-align: left;
            padding: 12px 16px;
            background: #f1f5f9;
            color: #475569;
            font-weight: 600;
            border-bottom: 2px solid var(--border);
        }
        table.data tbody td {
            padding: 12px 16px;
            border-bottom: 1px solid #f1f5f9;
        }
        table.data tbody tr:hover { background: #f8fafc; }
        .empty {
            padding: 36px 22px;
            text-align: center;
            color: var(--muted);
            font-size: 0.95rem;
        }
        /* 时段徽章：禁止窄列下逐字竖排 */
        .badge-am, .badge-pm {
            display: inline-block;
            white-space: nowrap;
            writing-mode: horizontal-tb;
            padding: 2px 8px;
            border-radius: 6px;
            font-size: 0.78rem;
            font-weight: 600;
            line-height: 1.35;
        }
        .badge-am { background: #dbeafe; color: #1d4ed8; }
        .badge-pm { background: #fef3c7; color: #b45309; }
        table.data th:nth-child(5),
        table.data td:nth-child(5) {
            white-space: nowrap;
            min-width: 4.5em;
        }
        .form-wrap { padding: 20px 22px 26px; }
        .form-row { margin-bottom: 16px; }
        .form-row label {
            display: block;
            font-size: 0.82rem;
            font-weight: 600;
            color: #334155;
            margin-bottom: 6px;
        }
        .form-row select, .form-row input[type="date"] {
            width: 100%;
            padding: 11px 12px;
            border: 1px solid var(--border);
            border-radius: 10px;
            font-size: 0.95rem;
            transition: border-color 0.2s, box-shadow 0.2s;
        }
        .form-row select:focus, .form-row input:focus {
            outline: none;
            border-color: var(--primary);
            box-shadow: 0 0 0 3px rgba(2, 132, 199, 0.15);
        }
        .period-group { display: flex; flex-wrap: wrap; gap: 12px 20px; margin-top: 4px; }
        .period-group label {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            font-weight: 500;
            cursor: pointer;
            margin: 0;
            white-space: nowrap;
        }
        .period-group input { accent-color: var(--primary); width: auto; }
        .fee-hint {
            margin-top: 8px;
            font-size: 0.82rem;
            color: var(--muted);
            padding: 10px 12px;
            background: #f8fafc;
            border-radius: 8px;
            border: 1px dashed #cbd5e1;
        }
        .fee-hint strong { color: var(--primary); }
        button.submit {
            width: 100%;
            margin-top: 8px;
            padding: 14px;
            border: none;
            border-radius: 10px;
            background: linear-gradient(90deg, var(--primary), #0ea5e9);
            color: #fff;
            font-size: 1rem;
            font-weight: 700;
            cursor: pointer;
            box-shadow: 0 8px 24px rgba(2, 132, 199, 0.35);
            transition: transform 0.15s, box-shadow 0.2s;
        }
        button.submit:hover {
            transform: translateY(-1px);
            box-shadow: 0 12px 28px rgba(2, 132, 199, 0.45);
        }
        .flash {
            margin-bottom: 20px;
            padding: 12px 16px;
            border-radius: 10px;
            font-size: 0.92rem;
        }
        .flash-ok { background: #ecfdf5; color: var(--success); border: 1px solid #a7f3d0; }
        .flash-err { background: #fef2f2; color: var(--danger); border: 1px solid #fecaca; }
    </style>
</head>
<body>
<nav class="topnav">
    <div>
        <span class="brand">门诊挂号 <span>系统</span></span>
        <span class="meta">｜ 病人：<strong><c:out value="${sessionScope.displayName}"/></strong>（<c:out value="${sessionScope.username}"/>）</span>
    </div>
    <div>
        <a href="${pageContext.request.contextPath}/index">返回主页</a>
        <a href="${pageContext.request.contextPath}/logout">退出登录</a>
    </div>
</nav>

<div class="wrap">
    <c:if test="${param.ok == '1'}">
        <div class="flash flash-ok">支付成功，挂号记录已生成，并已尝试向科室医生发送邮件通知。</div>
    </c:if>
    <c:choose>
        <c:when test="${param.err == 'save'}">
            <div class="flash flash-err">挂号写入失败（数据库异常或约束冲突），请稍后重试。</div>
        </c:when>
        <c:when test="${param.err == 'missing'}">
            <div class="flash flash-err">请完整选择科室、医生、就诊日期与时段。</div>
        </c:when>
        <c:when test="${param.err == 'invalid'}">
            <div class="flash flash-err">科室或医生编号无效。</div>
        </c:when>
        <c:when test="${param.err == 'period'}">
            <div class="flash flash-err">就诊时段无效，请选择上午或下午。</div>
        </c:when>
        <c:when test="${param.err == 'date'}">
            <div class="flash flash-err">就诊日期格式错误。</div>
        </c:when>
        <c:when test="${param.err == 'doctor'}">
            <div class="flash flash-err">医生与所选科室不匹配，请重新选择。</div>
        </c:when>
        <c:when test="${param.err == 'pay'}">
            <div class="flash flash-err">支付订单无效或已失效，请重新提交挂号。</div>
        </c:when>
        <c:when test="${not empty param.err}">
            <div class="flash flash-err">提交失败，请检查表单或筛选条件。</div>
        </c:when>
    </c:choose>

    <div class="layout">
        <section class="panel">
            <div class="panel-hd">我的挂号记录</div>
            <div class="panel-bd">
                <c:choose>
                    <c:when test="${empty registrationRows}">
                        <div class="empty">暂无挂号记录，请在右侧提交新的挂号。</div>
                    </c:when>
                    <c:otherwise>
                        <table class="data">
                            <thead>
                            <tr>
                                <th>挂号单号</th>
                                <th>科室</th>
                                <th>医生</th>
                                <th>就诊日</th>
                                <th>时段</th>
                                <th>实收(元)</th>
                                <th>状态</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="row" items="${registrationRows}">
                                <tr>
                                    <td><c:out value="${row.registrationNo}"/></td>
                                    <td><c:out value="${row.deptName}"/></td>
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
            </div>
        </section>

        <section class="panel">
            <div class="panel-hd">新建挂号</div>
            <div class="form-wrap">
                <form id="regForm" action="${pageContext.request.contextPath}/patient/register-submit" method="post">
                    <div class="form-row">
                        <label for="deptId">选择科室</label>
                        <select id="deptId" name="deptId" required>
                            <option value="">— 请选择科室 —</option>
                            <c:forEach var="d" items="${departments}">
                                <option value="${d.id}"><c:out value="${d.deptName}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-row">
                        <label for="doctorId">选择医生</label>
                        <select id="doctorId" name="doctorId" required disabled>
                            <option value="">— 请先选择科室 —</option>
                        </select>
                    </div>
                    <div class="form-row">
                        <label for="visitDate">就诊日期</label>
                        <input type="date" id="visitDate" name="visitDate" required/>
                    </div>
                    <div class="form-row">
                        <label>就诊时段</label>
                        <div class="period-group">
                            <label><input type="radio" name="period" value="08:00-12:00" checked/> 上午 08:00–12:00</label>
                            <label><input type="radio" name="period" value="14:00-17:30"/> 下午 14:00–17:30（费用 8 折）</label>
                        </div>
                    </div>
                    <div class="fee-hint" id="feeHint">
                        费用规则：<strong>上午档 08:00–12:00</strong>按医生基础挂号费；<strong>下午档 14:00–17:30</strong>为基础费 × <strong>0.8</strong>（与后端 <code>RegistrationFeeCalculator</code> 一致）。选择医生后将显示<strong>预估实收</strong>。
                    </div>
                    <button type="submit" class="submit">确认挂号</button>
                </form>
            </div>
        </section>
    </div>
</div>

<script type="text/javascript">
    const doctorsByDept = ${doctorsJson};
    const deptSelect = document.getElementById('deptId');
    const doctorSelect = document.getElementById('doctorId');
    const feeHint = document.getElementById('feeHint');

    function formatMoney(n) {
        return Number(n).toFixed(2);
    }

    var SLOT_MORNING = '08:00-12:00';
    var SLOT_AFTERNOON = '14:00-17:30';

    function calcPreview(base, period) {
        const b = parseFloat(base) || 0;
        if (period === SLOT_AFTERNOON || period === 'PM') {
            return formatMoney(b * 0.8);
        }
        return formatMoney(b);
    }

    function refreshDoctorOptions() {
        const deptId = deptSelect.value;
        doctorSelect.innerHTML = '';
        if (!deptId) {
            doctorSelect.disabled = true;
            doctorSelect.innerHTML = '<option value="">— 请先选择科室 —</option>';
            feeHint.innerHTML = '请先选择科室与医生。';
            return;
        }
        const list = doctorsByDept[deptId] || [];
        if (list.length === 0) {
            doctorSelect.disabled = true;
            doctorSelect.innerHTML = '<option value="">该科室暂无医生</option>';
            feeHint.innerHTML = '该科室暂无排班医生。';
            return;
        }
        doctorSelect.disabled = false;
        const opt0 = document.createElement('option');
        opt0.value = '';
        opt0.textContent = '— 请选择医生 —';
        doctorSelect.appendChild(opt0);
        list.forEach(function (doc) {
            const o = document.createElement('option');
            o.value = doc.id;
            o.textContent = doc.name + '（基础 ¥' + formatMoney(doc.fee) + '）';
            o.dataset.fee = doc.fee;
            doctorSelect.appendChild(o);
        });
        updateFeeHint();
    }

    function selectedPeriod() {
        const r = document.querySelector('input[name="period"]:checked');
        return r ? r.value : SLOT_MORNING;
    }

    function updateFeeHint() {
        const opt = doctorSelect.options[doctorSelect.selectedIndex];
        if (!opt || !opt.dataset.fee) {
            feeHint.innerHTML = '费用规则：<strong>上午档 08:00–12:00</strong>按基础费；<strong>下午档 14:00–17:30</strong>为基础费 × <strong>0.8</strong>。请选择医生查看预估。';
            return;
        }
        const base = opt.dataset.fee;
        const p = selectedPeriod();
        const preview = calcPreview(base, p);
        feeHint.innerHTML = '当前医生基础挂号费：<strong>¥' + formatMoney(base) + '</strong>；时段 <strong>' + p + '</strong> 下预估实收：<strong>¥' + preview + '</strong>（最终以服务器计算为准）。';
    }

    deptSelect.addEventListener('change', refreshDoctorOptions);
    doctorSelect.addEventListener('change', updateFeeHint);
    document.querySelectorAll('input[name="period"]').forEach(function (el) {
        el.addEventListener('change', updateFeeHint);
    });

    document.getElementById('visitDate').valueAsDate = new Date();
</script>
</body>
</html>
