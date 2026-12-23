package com.eric.auth.service;

import com.eric.mallcommon.api.CommonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @description 前台会员服务远程调用Service
 */
@FeignClient("mall-portal")
public interface UmsMemberService {

    @PostMapping("/sso/login")
    CommonResult login(@RequestParam("username") String username, @RequestParam("password") String password);

}
