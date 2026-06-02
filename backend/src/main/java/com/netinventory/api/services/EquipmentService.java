package com.netinventory.api.services;

import com.netinventory.api.models.Equipment;
import com.netinventory.api.repositories.EquipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EquipmentService {

    @Autowired
    private EquipmentRepository equipmentRepository;

    public List<Equipment> getAllEquipments() {
        return equipmentRepository.findAll();
    }

    public Equipment saveEquipment(Equipment equipment) {
        return equipmentRepository.save(equipment);
    }

    public Optional<Equipment> updateEquipment(Integer id, Equipment equipmentDetails) {
        return equipmentRepository.findById(id).map(existingEquipment -> {
            existingEquipment.setName(equipmentDetails.getName());
            existingEquipment.setBrand(equipmentDetails.getBrand());
            existingEquipment.setModel(equipmentDetails.getModel());
            existingEquipment.setSerialNumber(equipmentDetails.getSerialNumber());
            existingEquipment.setStatus(equipmentDetails.getStatus());
            existingEquipment.setProvider(equipmentDetails.getProvider());
            return equipmentRepository.save(existingEquipment);
        });
    }

    public Optional<Equipment> getById(Integer id) {
        return equipmentRepository.findById(id);
    }
}
