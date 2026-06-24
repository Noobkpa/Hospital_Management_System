package com.hospital.servlet;

import com.hospital.dao.PaymentOrderDao;
import com.hospital.dao.impl.PaymentOrderDaoImpl;
import com.hospital.entity.PaymentOrder;
import com.hospital.service.AlipayService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(name = "AlipayStartServlet", urlPatterns = "/pay/alipay/start")
public class AlipayStartServlet extends HttpServlet {
    private final PaymentOrderDao paymentOrderDao = new PaymentOrderDaoImpl();
    private final AlipayService alipayService = new AlipayService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || !"patient".equals(session.getAttribute(LoginServlet.SESSION_ROLE))) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        String outTradeNo = trim(req.getParameter("outTradeNo"));
        PaymentOrder order = paymentOrderDao.findByOutTradeNo(outTradeNo);
        Integer patientId = parseIntegerId(session.getAttribute(LoginServlet.SESSION_PATIENT_ID));
        if (order == null || patientId == null || !patientId.equals(order.getPatientId())) {
            resp.sendRedirect(req.getContextPath() + "/patient/dashboard?err=pay");
            return;
        }
        if (PaymentOrder.STATUS_PAID.equals(order.getStatus())) {
            resp.sendRedirect(req.getContextPath() + "/patient/dashboard?ok=1");
            return;
        }
        if (!alipayService.isReady()) {
            resp.sendRedirect(req.getContextPath() + "/pay/alipay/mock?outTradeNo=" + order.getOutTradeNo());
            return;
        }

        String form = alipayService.buildPagePayForm(order, "门诊挂号费-" + order.getOutTradeNo());
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");
        resp.getWriter().write(form);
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
}
