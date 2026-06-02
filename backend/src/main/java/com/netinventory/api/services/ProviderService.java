package com.netinventory.api.services;

import com.netinventory.api.models.Provider;
import com.netinventory.api.repositories.ProviderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProviderService {

    @Autowired
    private ProviderRepository providerRepository;

    public List<Provider> getAllProviders() {
        return providerRepository.findAll();
    }

    public Provider saveProvider(Provider provider) {
        return providerRepository.save(provider);
    }
}
