package com.netinventory.api.controllers;

import com.netinventory.api.models.Review;
import com.netinventory.api.services.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/Reviews")
@CrossOrigin(origins = "*")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @GetMapping
    public List<Review> getReviews() {
        return reviewService.getAllReviews();
    }

    @PostMapping
    public ResponseEntity<Review> postReview(@RequestBody Review review) {
        Review created = reviewService.saveReview(review);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> putReview(@PathVariable Integer id, @RequestBody Review review) {
        if (!id.equals(review.getId())) {
            return ResponseEntity.badRequest().body("El ID de la ruta no coincide con el cuerpo de la petición");
        }

        Optional<Review> updated = reviewService.updateReview(id, review);
        if (updated.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
