package com.macro.mall.portal.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

/**
 * 发票申请资格规则计算请求（IF-002 请求 DTO）
 * 字段与 mall-demo 侧 InvoiceEligibilityRuleRequest 对齐
 */
public class InvoiceEligibilityRuleRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单状态：0->待付款；1->待发货；2->已发货；3->已完成；4->已关闭；5->无效订单")
    private Integer orderStatus;

    @Schema(description = "支付时间，格式 yyyy-MM-dd HH:mm:ss，未支付时为 null")
    private String paymentTime;

    public Integer getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getPaymentTime() {
        return paymentTime;
    }

    public void setPaymentTime(String paymentTime) {
        this.paymentTime = paymentTime;
    }
}
