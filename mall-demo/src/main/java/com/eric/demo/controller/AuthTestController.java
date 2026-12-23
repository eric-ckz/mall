package com.eric.demo.controller;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import com.eric.mallcommon.api.CommonResult;
import com.eric.mallcommon.constant.AuthConstant;
import com.eric.mallcommon.dto.UserDto;
import com.eric.mallcommon.service.RedisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "AuthTestController", description = "Stage 3 Sa-Token 网关鉴权演练探针")
@RestController
@RequestMapping("/auth-test")
public class AuthTestController {

    @Autowired
    private RedisService redisService;

    @Operation(summary = "模拟后台管理员登录并初始化两条权限规则")
    @PostMapping("/mockAdminLogin")
    public CommonResult<SaTokenInfo> mockAdminLogin() {
        // 1. 写入测试路径权限规则到 Redis Hash（模拟 Stage 4 的 UmsResourceService.initPathResourceMap）
        redisService.hSet(AuthConstant.PATH_RESOURCE_MAP, "/mall-demo/auth-test/brand", "1:品牌查看");
        redisService.hSet(AuthConstant.PATH_RESOURCE_MAP, "/mall-demo/auth-test/secret", "99:超级机密");

        // 2. 登录并往 Session 写入当前用户及权限列表（故意只给 1:品牌查看，不给 99:超级机密）
        StpUtil.login(1L);
        UserDto userDto = UserDto.builder()
                .id(1L)
                .username("admin")
                .clientId(AuthConstant.ADMIN_CLIENT_ID)
                .permissionList(List.of("1:品牌查看"))
                .build();
        StpUtil.getSession().set(AuthConstant.STP_ADMIN_INFO, userDto);
        return CommonResult.success(StpUtil.getTokenInfo());
    }

    @Operation(summary = "受保护接口：需要 1:品牌查看 权限（预期 200）")
    @GetMapping("/brand")
    public CommonResult<String> brand() {
        return CommonResult.success("拥有 [1:品牌查看] 权限，网关放行成功！当前登录ID=" + StpUtil.getLoginIdAsLong());
    }

    @Operation(summary = "受保护接口：需要 99:超级机密 权限（预期被网关拦成 403）")
    @GetMapping("/secret")
    public CommonResult<String> secret() {
        return CommonResult.success("超级机密数据");
    }
}