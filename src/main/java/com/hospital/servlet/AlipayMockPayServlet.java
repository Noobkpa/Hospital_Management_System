package com.hospital.servlet;

import com.hospital.dao.DoctorDao;
import com.hospital.dao.PaymentOrderDao;
import com.hospital.dao.impl.DoctorDaoImpl;
import com.hospital.dao.impl.PaymentOrderDaoImpl;
import com.hospital.entity.Doctor;
import com.hospital.entity.PaymentOrder;
import com.hospital.service.PaymentCompletionService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(name = "AlipayMockPayServlet", urlPatterns = "/pay/alipay/mock")
public class AlipayMockPayServlet extends HttpServlet {
    private final PaymentOrderDao paymentOrderDao = new PaymentOrderDaoImpl();
    private final DoctorDao doctorDao = new DoctorDaoImpl();
    private final PaymentCompletionService completionService = new PaymentCompletionService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || !"patient".equals(session.getAttribute(LoginServlet.SESSION_ROLE))) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }
        PaymentOrder order = loadOwnedOrder(req, resp, session);
        if (order == null) {
            return;
        }
        Doctor doctor = doctorDao.findById(order.getDoctorId());
        String doctorName = doctor != null ? doctor.getDoctorName() : "医生ID " + order.getDoctorId();

        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");
        resp.getWriter().write("<!doctype html><html lang=\"zh-CN\"><head><meta charset=\"UTF-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
                + "<title>支付宝沙箱模拟支付</title>"
                + "<style>body{font-family:Segoe UI,Microsoft YaHei,sans-serif;background:#eef2f7;margin:0;padding:40px;}"
                + ".card{max-width:520px;margin:auto;background:#fff;border-radius:12px;padding:28px;box-shadow:0 16px 40px rgba(15,23,42,.12)}"
                + "h1{font-size:22px;margin:0 0 12px}.row{display:flex;justify-content:space-between;border-bottom:1px solid #e5e7eb;padding:10px 0;color:#334155}"
                + ".amount{font-size:30px;font-weight:800;color:#0f766e}.actions{margin-top:24px;display:flex;gap:12px}.btn{border:0;border-radius:8px;padding:12px 18px;font-weight:700;cursor:pointer}"
                + ".primary{background:#1677ff;color:white}.ghost{background:#f1f5f9;color:#334155;text-decoration:none}</style></head><body>"
                + "<div class=\"card\"><h1>支付宝沙箱模拟支付</h1>"
                + "<p>当前未配置支付宝沙箱密钥，此页面用于实验演示：点击确认后按支付成功处理。</p>"
                + "<div class=\"row\"><span>订单号</span><strong>" + escape(order.getOutTradeNo()) + "</strong></div>"
                + "<div class=\"row\"><span>医生</span><strong>" + escape(doctorName) + "</strong></div>"
                + "<div class=\"row\"><span>就诊日期</span><strong>" + order.getVisitDate() + "</strong></div>"
                + "<div class=\"row\"><span>就诊时段</span><strong>" + escape(order.getPeriod()) + "</strong></div>"
                + "<p>应付金额</p><div class=\"amount\">¥" + order.getTotalAmount() + "</div>"
                + "<form class=\"actions\" method=\"post\" action=\"" + req.getContextPath() + "/pay/alipay/mock\">"
                + "<input type=\"hidden\" name=\"outTradeNo\" value=\"" + escape(order.getOutTradeNo()) + "\">"
                + "<button class=\"btn primary\" type=\"submit\">确认已支付</button>"
                + "<a class=\"btn ghost\" href=\"" + req.getContextPath() + "/patient/dashboard\">返回</a>"
                + "</form></div></body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || !"patient".equals(session.getAttribute(LoginServlet.SESSION_ROLE))) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }
        PaymentOrder order = loadOwnedOrder(req, resp, session);
        if (order == null) {
            return;
        }
        completionService.completePaidOrder(order.getOutTradeNo(), "MOCK-" + order.getOutTradeNo());
        resp.sendRedirect(req.getContextPath() + "/patient/dashboard?ok=1");
    }

    private PaymentOrder loadOwnedOrder(HttpServletRequest req, HttpServletResponse resp, HttpSession session) throws IOException {
        String outTradeNo = trim(req.getParameter("outTradeNo"));
        PaymentOrder order = paymentOrderDao.findByOutTradeNo(outTradeNo);
        Integer patientId = parseIntegerId(session.getAttribute(LoginServlet.SESSION_PATIENT_ID));
        if (order == null || patientId == null || !patientId.equals(order.getPatientId())) {
            resp.sendRedirect(req.getContextPath() + "/patient/dashboard?err=pay");
            return null;
        }
        if (PaymentOrder.STATUS_PAID.equals(order.getStatus())) {
            resp.sendRedirect(req.getContextPath() + "/patient/dashboard?ok=1");
            return null;
        }
        return order;
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private static Integer parseIntegerId(Object raw) {
        if (raw == null) {
            return null;
        }
        try {
            return Integer.parseInt(raw.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String escape(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
