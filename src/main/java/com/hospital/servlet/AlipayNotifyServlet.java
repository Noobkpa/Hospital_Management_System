package com.hospital.servlet;

import com.hospital.entity.PaymentOrder;
import com.hospital.service.AlipayService;
import com.hospital.service.PaymentCompletionService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "AlipayNotifyServlet", urlPatterns = "/pay/alipay/notify")
public class AlipayNotifyServlet extends HttpServlet {
    private final AlipayService alipayService = new AlipayService();
    private final PaymentCompletionService completionService = new PaymentCompletionService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!alipayService.verify(req.getParameterMap())) {
            resp.getWriter().write("failure");
            return;
        }

        String tradeStatus = trim(req.getParameter("trade_status"));
        String outTradeNo = trim(req.getParameter("out_trade_no"));
        String tradeNo = trim(req.getParameter("trade_no"));
        if ("TRADE_SUCCESS".equalsIgnoreCase(tradeStatus) || "TRADE_FINISHED".equalsIgnoreCase(tradeStatus)) {
            PaymentOrder order = completionService.completePaidOrder(outTradeNo, tradeNo);
            if (order == null) {
                resp.getWriter().write("failure");
                return;
            }
            resp.getWriter().write("success");
            return;
        }

        completionService.markFailed(outTradeNo, tradeNo);
        resp.getWriter().write("success");
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
