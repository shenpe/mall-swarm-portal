package com.macro.mall.portal.service;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.portal.domain.InvoiceEligibilityRuleRequest;
import com.macro.mall.portal.domain.InvoiceEligibilityRuleResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * 发票申请资格规则计算服务Feign客户端（调用 mall-demo）
 * 接口契约见 IF-002：POST /invoice/eligibility/check
 */
@FeignClient(name = "mall-demo")
public interface InvoiceEligibilityFeignClient {

    /**
     * 计算订单发票申请资格
     *
     * @param request 订单状态与支付时间
     * @return 资格结果、原因编码、原因说明与申请截止时间
     */
    @RequestMapping(value = "/invoice/eligibility/check", method = RequestMethod.POST)
    CommonResult<InvoiceEligibilityRuleResult> checkEligibility(@RequestBody InvoiceEligibilityRuleRequest request);
}
