package com.dashfly.core.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dashfly.core.service.AddressSearchService;

@RestController
@RequestMapping("/api/address")
public class AddressSearchController {

    @Autowired
    private AddressSearchService addressSearchService;

    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> search(@RequestParam(name = "keyword") String keyword,
                                         @RequestParam(name = "page", defaultValue = "1") int page,
                                         @RequestParam(name = "size", defaultValue = "10") int size) {
        
        Map<String, Object> result = addressSearchService.searchAddress(keyword, page, size);
       
        
        return ResponseEntity.ok(result);
    }
}