package com.jingnan.service;

import com.jingnan.dao.EmailLogDao;
import com.jingnan.dao.UserDao;
import com.jingnan.domain.EmailLog;
import com.jingnan.domain.Order;
import com.jingnan.domain.OrderItem;
import com.jingnan.domain.User;
import jakarta.mail.internet.InternetAddress;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 邮件通知服务。
 *
 * <p>付款成功后生成 HTML 邮件。若配置了 SMTP（app.mail-enabled=true）则真实投递，
 * 否则把邮件正文保存在 email_logs 表中，可在站内直接预览，保证功能可演示、可验收。</p>
 */
@Service
public class MailService {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);

    private final JavaMailSender mailSender;
    private final EmailLogDao emailLogDao;
    private final UserDao userDao;
    private final boolean enabled;
    private final String from;

    public MailService(JavaMailSender mailSender,
                       EmailLogDao emailLogDao,
                       UserDao userDao,
                       @Value("${app.mail-enabled:false}") boolean enabled,
                       @Value("${app.mail-from:no-reply@jingnan.store}") String from) {
        this.mailSender = mailSender;
        this.emailLogDao = emailLogDao;
        this.userDao = userDao;
        this.enabled = enabled;
        this.from = from;
    }

    /** 付款成功通知 */
    public void sendPaymentMail(Order order) {
        String subject = "【京南百货】订单 " + order.getOrderNo() + " 付款成功";
        String body = buildHtml(order, "付款成功，正在备货",
                "我们已收到您支付的 ¥" + money(order.getTotalAmount()) + "，商品正在打包，感谢您在京南百货购物。",
                null);
        deliver(order, "PAYMENT", subject, body);
    }

    /** 发货通知 */
    public void sendShippedMail(Order order) {
        String subject = "【京南百货】订单 " + order.getOrderNo() + " 已发货";
        String body = buildHtml(order, "您的包裹已发出",
                "订单已交付快递，请留意物流信息。感谢您在京南百货购物。",
                "快递单号：" + (order.getTrackingNo() == null ? "—" : order.getTrackingNo()));
        deliver(order, "SHIPPED", subject, body);
    }

    private void deliver(Order order, String type, String subject, String html) {
        User user = userDao.findById(order.getUserId()).orElse(null);
        String to = user == null ? "" : user.getEmail();
        EmailLog emailLog = new EmailLog();
        emailLog.setOrderId(order.getId());
        emailLog.setType(type);
        emailLog.setToEmail(to);
        emailLog.setSubject(subject);
        emailLog.setContent(html);
        emailLog.setSuccess(false);

        if (enabled) {
            try {
                var message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
                helper.setFrom(InternetAddress.parse(from)[0]);
                helper.setTo(InternetAddress.parse(to)[0]);
                helper.setSubject(subject);
                helper.setText(html, true);
                mailSender.send(message);
                emailLog.setSuccess(true);
            } catch (Exception e) {
                log.warn("邮件发送失败: {}", e.getMessage());
                emailLog.setErrorMessage(truncate(e.getMessage(), 250));
            }
        } else {
            emailLog.setErrorMessage("演示模式：未配置 SMTP，邮件内容已存档，可在站内预览");
        }
        emailLogDao.insert(emailLog);
    }

    private String buildHtml(Order order, String heading, String intro, String extra) {
        StringBuilder items = new StringBuilder();
        for (OrderItem item : order.getItems()) {
            items.append("<tr>")
                    .append("<td style=\"padding:12px 0;border-bottom:1px solid #E7E1D6;color:#1A1815;\">")
                    .append(escape(item.getProductName()))
                    .append(" <span style=\"color:#8A847A;\">× ").append(item.getQuantity()).append("</span></td>")
                    .append("<td style=\"padding:12px 0;border-bottom:1px solid #E7E1D6;text-align:right;color:#1A1815;\">¥")
                    .append(money(item.getSubtotal())).append("</td>")
                    .append("</tr>");
        }
        return "<div style=\"margin:0;padding:32px 16px;background:#F6F3ED;font-family:'PingFang SC','Microsoft YaHei',Arial,sans-serif;\">"
                + "<div style=\"max-width:560px;margin:0 auto;background:#FFFDF8;border:1px solid #E7E1D6;\">"
                + "<div style=\"padding:28px 32px;border-bottom:1px solid #E7E1D6;\">"
                + "<div style=\"font-size:24px;color:#1A1815;letter-spacing:4px;\">京南百货</div>"
                + "</div>"
                + "<div style=\"padding:32px;\">"
                + "<h1 style=\"margin:0 0 12px;font-size:20px;color:#1A1815;font-weight:600;\">" + heading + "</h1>"
                + "<p style=\"margin:0 0 20px;line-height:1.8;color:#4A453D;\">" + intro + "</p>"
                + "<table style=\"width:100%;border-collapse:collapse;font-size:14px;\">"
                + "<tr><td style=\"padding:6px 0;color:#8A847A;\">订单编号</td><td style=\"padding:6px 0;text-align:right;color:#1A1815;\">"
                + order.getOrderNo() + "</td></tr>"
                + "<tr><td style=\"padding:6px 0;color:#8A847A;\">收货人</td><td style=\"padding:6px 0;text-align:right;color:#1A1815;\">"
                + escape(order.getReceiverName()) + " " + escape(order.getReceiverPhone()) + "</td></tr>"
                + "<tr><td style=\"padding:6px 0;color:#8A847A;\">收货地址</td><td style=\"padding:6px 0;text-align:right;color:#1A1815;\">"
                + escape(order.getReceiverAddress()) + "</td></tr>"
                + "</table>"
                + "<div style=\"margin:24px 0 8px;font-size:12px;letter-spacing:2px;color:#8A847A;\">订单明细</div>"
                + "<table style=\"width:100%;border-collapse:collapse;font-size:14px;\">" + items + "</table>"
                + "<div style=\"margin-top:16px;text-align:right;font-size:16px;color:#1A1815;\">合计 <strong>¥"
                + money(order.getTotalAmount()) + "</strong></div>"
                + (extra == null ? "" : "<div style=\"margin-top:16px;padding:12px;background:#F3EEE4;color:#4A453D;font-size:13px;\">"
                + escape(extra) + "</div>")
                + "</div>"
                + "<div style=\"padding:20px 32px;border-top:1px solid #E7E1D6;font-size:12px;color:#8A847A;line-height:1.8;\">"
                + "本邮件由系统自动发送，请勿直接回复。<br>"
                + "京南百货 · 为日常，选一件耐用的好物。"
                + "</div>"
                + "</div></div>";
    }

    private static String money(BigDecimal value) {
        return value == null ? "0.00" : value.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }

    private static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    private static String truncate(String text, int max) {
        if (text == null) {
            return null;
        }
        return text.length() <= max ? text : text.substring(0, max);
    }
}
