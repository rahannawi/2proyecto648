package com.netinventory.api.controllers;

import com.netinventory.api.models.Provider;
import com.netinventory.api.services.ProviderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/Providers")
@CrossOrigin(origins = "*")
public class ProviderController {

    @Autowired
    private ProviderService providerService;

    @GetMapping
    public List<Provider> getProviders() {
        return providerService.getAllProviders();
    }

    @PostMapping
    public ResponseEntity<Provider> postProvider(@RequestBody Provider provider) {
        Provider created = providerService.saveProvider(provider);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }
}
