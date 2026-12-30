package com.macro.mall.portal.service;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.portal.domain.InvoiceEligibilityRuleRequest;
import com.macro.mall.portal.domain.InvoiceEligibilityRuleResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * 发票申请资格规则服务 Feign 客户端（IF-002）
 * 指向 mall-demo 提供的内部规则接口
 */
@FeignClient(name = "mall-demo")
public interface InvoiceEligibilityFeignClient {

    /**
     * 调用 mall-demo 计算订单发票申请资格
     */
    @RequestMapping(value = "/invoice/eligibility/check", method = RequestMethod.POST)
    CommonResult<InvoiceEligibilityRuleResult> checkEligibility(@RequestBody InvoiceEligibilityRuleRequest request);
}
