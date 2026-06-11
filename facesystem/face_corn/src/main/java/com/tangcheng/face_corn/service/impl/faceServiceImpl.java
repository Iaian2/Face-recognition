package com.tangcheng.face_corn.service.impl;

import com.alibaba.fastjson.JSON;
import com.tangcheng.face_corn.service.faceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class faceServiceImpl implements faceService {

    @Autowired
    private RedisTemplate redisTemplate;

    private static final String DESCRIPTOR_PREFIX = "desc_";
    private static final double MATCH_THRESHOLD = 0.6;

    @Override
    public void loadFaceDescriptor(String username, List<Double> descriptor) {
        String key = DESCRIPTOR_PREFIX + username;
        String jsonStr = JSON.toJSONString(descriptor);
        redisTemplate.opsForValue().set(key, jsonStr);
        System.out.println("Descriptor loaded: " + username);
    }

    @Override
    public String searchFaceDescriptor(List<Double> targetDescriptor, List<String> userList) {
        String bestMatch = null;
        double bestDistance = Double.MAX_VALUE;

        for (String username : userList) {
            String key = DESCRIPTOR_PREFIX + username;
            String jsonStr = (String) redisTemplate.opsForValue().get(key);
            if (jsonStr == null) continue;

            List<Double> storedDescriptor = JSON.parseArray(jsonStr, Double.class);
            double distance = euclideanDistance(targetDescriptor, storedDescriptor);

            if (distance < bestDistance) {
                bestDistance = distance;
                bestMatch = username;
            }
        }

        if (bestDistance < MATCH_THRESHOLD) {
            System.out.println("Match: " + bestMatch + " distance=" + bestDistance);
            return bestMatch;
        }
        return null;
    }

    @Override
    public void delFaceDescriptor(List<String> userList) {
        for (String username : userList) {
            redisTemplate.delete(DESCRIPTOR_PREFIX + username);
        }
    }

    @Override
    public Set<String> getfaceList() {
        return redisTemplate.keys(DESCRIPTOR_PREFIX + "*");
    }

    private double euclideanDistance(List<Double> a, List<Double> b) {
        double sum = 0;
        int len = Math.min(a.size(), b.size());
        for (int i = 0; i < len; i++) {
            double diff = a.get(i) - b.get(i);
            sum += diff * diff;
        }
        return Math.sqrt(sum);
    }
}
