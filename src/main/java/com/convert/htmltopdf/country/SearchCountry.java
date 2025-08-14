package com.convert.htmltopdf.country;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class SearchCountry {

    public Province searchProvine(String key){
        String tinh_tp;
        try {
            Resource resource = new ClassPathResource("VietNam/tinh_tp.json");

            // Sử dụng BufferedReader để đọc nội dung từ Resource
            BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder tinh = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                tinh.append(line).append("\n");
            }

            tinh_tp = tinh.toString();
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Province> provinceMap = new HashMap<>();
        try {
            provinceMap = objectMapper.readValue(tinh_tp, new TypeReference<Map<String, Province>>() {});
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return provinceMap.get(key);
    }
    public District searchDistrict(String key, String provinceId) {
        String nameJsonFile = provinceId + ".json";
        String quan_huyen;
        try {
            // Sử dụng ClassPathResource để đọc tệp từ thư mục resources
            Resource resource = new ClassPathResource("VietNam/quan-huyen/" + nameJsonFile);

            // Sử dụng BufferedReader để đọc nội dung từ Resource
            BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder tinh = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                tinh.append(line).append("\n");
            }

            quan_huyen = tinh.toString();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, District> districtMap = new HashMap<>();
        try {
            districtMap = objectMapper.readValue(quan_huyen, new TypeReference<Map<String, District>>() {});
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return districtMap.get(key);
    }
    public Wards searchWards(String key, String district) {
        String nameJsonFile = district + ".json";
        String xa_phuong;
        try {
            // Sử dụng ClassPathResource để đọc tệp từ thư mục resources
            Resource resource = new ClassPathResource("VietNam/xa-phuong/" + nameJsonFile);

            // Sử dụng BufferedReader để đọc nội dung từ Resource
            BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder tinh = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                tinh.append(line).append("\n");
            }

            xa_phuong = tinh.toString();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Wards> wardsMap = new HashMap<>();
        try {
            wardsMap = objectMapper.readValue(xa_phuong, new TypeReference<Map<String, Wards>>() {});
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return wardsMap.get(key);
    }



}
