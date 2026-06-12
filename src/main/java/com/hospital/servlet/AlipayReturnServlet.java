package com.hospital.servlet;

import com.hospital.entity.PaymentOrder;
import com.hospital.service.AlipayService;
import com.hospital.service.PaymentCompletionService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "AlipayReturnServlet", urlPatterns = "/pay/alipay/return")
public class AlipayReturnServlet extends HttpServlet {
    private final AlipayService alipayService = new AlipayService();
    private final PaymentCompletionService completionService = new PaymentCompletionService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");
        if (!alipayService.verify(req.getParameterMap())) {
            resp.getWriter().write("<h2>支付结果验签失败</h2><p><a href=\"" + req.getContextPath()
                    + "/patient/dashboard\">返回病人工作台</a></p>");
            return;
        }

        String outTradeNo = trim(req.getParameter("out_trade_no"));
        String tradeNo = trim(req.getParameter("trade_no"));
        PaymentOrder order = completionService.completePaidOrder(outTradeNo, tradeNo);
        if (order == null) {
            resp.getWriter().write("<h2>未找到支付订单</h2><p>订单号：" + escapeHtml(outTradeNo) + "</p>");
            return;
        }
        resp.getWriter().write("<h2>支付成功，挂号已生成</h2><p>订单号：" + escapeHtml(order.getOutTradeNo())
                + "</p><p><a href=\"" + req.getContextPath() + "/patient/dashboard\">返回病人工作台</a></p>");
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private static String escapeHtml(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
