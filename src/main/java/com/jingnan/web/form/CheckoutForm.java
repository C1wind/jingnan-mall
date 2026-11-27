package com.jingnan.web.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 结算表单：收货信息。
 */
public class CheckoutForm {

    @NotBlank(message = "请输入收货人姓名")
    @Size(max = 32, message = "收货人姓名过长")
    private String receiverName;

    @NotBlank(message = "请输入联系电话")
    @Pattern(regexp = "^1\\d{10}$", message = "请输入 11 位手机号")
    private String receiverPhone;

    @NotBlank(message = "请输入收货地址")
    @Size(min = 5, max = 200, message = "收货地址需 5-200 个字符")
    private String receiverAddress;

    @Size(max = 200, message = "备注最多 200 个字符")
    private String remark;

    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }

    public String getReceiverPhone() { return receiverPhone; }
    public void setReceiverPhone(String receiverPhone) { this.receiverPhone = receiverPhone; }

    public String getReceiverAddress() { return receiverAddress; }
    public void setReceiverAddress(String receiverAddress) { this.receiverAddress = receiverAddress; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
