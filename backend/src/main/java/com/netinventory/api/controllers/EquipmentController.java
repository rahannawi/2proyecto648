package com.netinventory.api.controllers;

import com.netinventory.api.models.Equipment;
import com.netinventory.api.services.EquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/Equipments")
@CrossOrigin(origins = "*")
public class EquipmentController {

    @Autowired
    private EquipmentService equipmentService;

    @GetMapping
    public List<Equipment> getEquipments() {
        return equipmentService.getAllEquipments();
    }

    @PostMapping
    public ResponseEntity<Equipment> postEquipment(@RequestBody Equipment equipment) {
        Equipment created = equipmentService.saveEquipment(equipment);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> putEquipment(@PathVariable Integer id, @RequestBody Equipment equipment) {
        if (!id.equals(equipment.getId())) {
            return ResponseEntity.badRequest().body("El ID de la ruta no coincide con el cuerpo de la petición");
        }

        Optional<Equipment> updated = equipmentService.updateEquipment(id, equipment);
        if (updated.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
