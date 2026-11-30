package com.jingnan.domain;

import java.time.LocalDateTime;

/**
 * 邮件发送记录。即使本地未配置 SMTP，也会把邮件正文存入数据库，
 * 便于在站内预览、截图与验收"邮件通知"功能。
 */
public class EmailLog {

    private Long id;
    private Long orderId;
    private String orderNo;
    private String type;
    private String toEmail;
    private String subject;
    private String content;
    private boolean success;
    private String errorMessage;
    private LocalDateTime createdAt;

    public String getTypeLabel() {
        return "PAYMENT".equals(type) ? "付款成功通知" : "发货通知";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getToEmail() { return toEmail; }
    public void setToEmail(String toEmail) { this.toEmail = toEmail; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
