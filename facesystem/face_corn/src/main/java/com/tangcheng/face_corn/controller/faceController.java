package com.tangcheng.face_corn.controller;

import com.tangcheng.face_corn.service.faceService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import result.Result;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
public class faceController {

    @Autowired
    faceService faceService;

    @ApiOperation("加载人脸描述符")
    @PostMapping("/loadDescriptor")
    public void loadDescriptor(@RequestBody Map<String, Object> body) {
        String username = (String) body.get("username");
        @SuppressWarnings("unchecked")
        List<Double> descriptor = (List<Double>) body.get("descriptor");
        faceService.loadFaceDescriptor(username, descriptor);
    }

    @ApiOperation("人脸描述符搜索")
    @PostMapping("/searchDescriptor")
    public Result searchDescriptor(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Double> descriptor = (List<Double>) body.get("descriptor");
        @SuppressWarnings("unchecked")
        List<String> userList = (List<String>) body.get("userList");
        String username = faceService.searchFaceDescriptor(descriptor, userList);
        return Result.ok().data("username", username);
    }

    @ApiOperation("删除人脸描述符")
    @PutMapping("/delDescriptor")
    public void delDescriptor(@RequestBody List<String> userList) {
        faceService.delFaceDescriptor(userList);
    }

    @ApiOperation("获取 Redis 中的人脸列表")
    @GetMapping("/getredisfaceList")
    public Set<String> getredisfaceList() {
        return faceService.getfaceList();
    }
}
