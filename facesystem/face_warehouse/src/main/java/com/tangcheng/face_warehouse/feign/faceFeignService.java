package com.tangcheng.face_warehouse.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import result.Result;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
@FeignClient(value = "FACE-CORN")
public interface faceFeignService {

    @PostMapping("/loadDescriptor")
    public void loadDescriptor(@RequestBody Map<String, Object> body);

    @PostMapping("/searchDescriptor")
    public Result searchDescriptor(@RequestBody Map<String, Object> body);

    @PutMapping("/delDescriptor")
    public void delDescriptor(@RequestBody List<String> userList);

    @GetMapping("/getredisfaceList")
    public Set<String> getredisfaceList();
}
