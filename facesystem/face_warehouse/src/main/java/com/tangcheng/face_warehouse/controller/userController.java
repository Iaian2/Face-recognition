package com.tangcheng.face_warehouse.controller;

import com.alibaba.fastjson.JSONObject;
import com.tangcheng.face_warehouse.feign.faceFeignService;
import com.tangcheng.face_warehouse.model.Config;
import com.tangcheng.face_warehouse.model.UserInfo;
import com.tangcheng.face_warehouse.model.adminEneity;
import com.tangcheng.face_warehouse.model.vo.login;
import com.tangcheng.face_warehouse.model.vo.ossset;
import com.tangcheng.face_warehouse.service.adminService;
import com.tangcheng.face_warehouse.service.fileService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import result.Result;
import result.ResultCodeEnum;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Api("管理员相关操作")
@RestController
@RequestMapping("/admin")
@CrossOrigin
public class userController {

    @Autowired
    adminService adminService;
    @Autowired
    fileService fileService;
    @Autowired
    faceFeignService faceFeignService;

    @ApiOperation("查询所有管理员")
    @GetMapping("/findAll/{token}")
    public Result findAllAdmin() {
        List<adminEneity> adminEneities = adminService.finAlladmin();
        return Result.ok(ResultCodeEnum.SUCCESS).data("userList", adminEneities);
    }

    @ApiOperation("登录")
    @PostMapping("/login")
    public Result login(@RequestBody login login) {
        adminEneity userInfo = adminService.login(login.getUsername(), login.getPassword());
        if (userInfo == null) {
            return Result.error(ResultCodeEnum.ERROR_PASSWORD);
        } else {
            return Result.ok(ResultCodeEnum.SUCCESS).data("token", "admin_token");
        }
    }

    @ApiOperation("获取登录用户信息")
    @GetMapping("/info/{token}")
    public Result getUserInfo(@PathVariable("token") String token) {
        return Result.ok(ResultCodeEnum.SUCCESS).data("userInfo", "");
    }

    @ApiOperation("查看人脸库")
    @GetMapping("/faceList")
    public Result getFaceList() {
        List<UserInfo> userList = adminService.getUserList("0");
        return Result.ok(ResultCodeEnum.SUCCESS).data("data", userList);
    }

    @ApiOperation("获取OSS配置信息")
    @GetMapping("/getOssInfo")
    public Result getOssInfo() {
        List<Config> oss = adminService.getOssConfig("oss");
        return Result.ok(ResultCodeEnum.SUCCESS).data("data", oss);
    }

    @ApiOperation("保存OSS配置信息")
    @PostMapping("/saveOssInfo")
    public Result saveOssInfo(@RequestBody ossset ossset) {
        adminService.saveOssConfig(ossset);
        return Result.ok();
    }

    @ApiOperation("获取系统状态")
    @PostMapping("/getSystemState")
    public Result systemState() {
        Set<String> strings = faceFeignService.getredisfaceList();
        List<String> usernameList = adminService.findUsernameList();
        return Result.ok().data("redisDate", strings).data("mysqlDate", usernameList);
    }

    // ========== 基于 face-api.js 描述符的人脸注册与识别 ==========

    @ApiOperation("描述符注册人脸")
    @PostMapping("/faceDesignByDescriptor")
    public Result faceDesignByDescriptor(@RequestBody Map<String, Object> body) {
        String username = (String) body.get("username");
        @SuppressWarnings("unchecked")
        List<Double> descriptor = (List<Double>) body.get("descriptor");
        UserInfo userInfo = new UserInfo();
        userInfo.setUserName(username);
        userInfo.setUserSex((String) body.getOrDefault("sex", "未知"));
        try {
            adminService.insertUser(userInfo);
        } catch (Exception e) {
            return Result.error(ResultCodeEnum.USER_ALREADYSAVE);
        }
        Map<String, Object> feignBody = new java.util.HashMap<>();
        feignBody.put("username", username);
        feignBody.put("descriptor", descriptor);
        faceFeignService.loadDescriptor(feignBody);
        return Result.ok().data("username", username);
    }

    @ApiOperation("描述符人脸搜索")
    @PostMapping("/facesearchByDescriptor")
    public Result facesearchByDescriptor(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Double> descriptor = (List<Double>) body.get("descriptor");
        List<String> usernameList = adminService.findUsernameList();
        Map<String, Object> feignBody = new java.util.HashMap<>();
        feignBody.put("descriptor", descriptor);
        feignBody.put("userList", usernameList);
        return faceFeignService.searchDescriptor(feignBody);
    }
}
