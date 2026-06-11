package com.tangcheng.face_corn.service;

import java.util.List;
import java.util.Set;

public interface faceService {

    /**
     * 加载人脸描述符到 Redis
     */
    public void loadFaceDescriptor(String username, List<Double> descriptor);

    /**
     * 基于描述符的人脸搜索（欧氏距离比对）
     */
    public String searchFaceDescriptor(List<Double> descriptor, List<String> userList);

    /**
     * 删除人脸描述符
     */
    public void delFaceDescriptor(List<String> userList);

    /**
     * 获取所有人脸列表
     */
    public Set<String> getfaceList();

}
