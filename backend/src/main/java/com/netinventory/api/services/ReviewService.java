package com.netinventory.api.services;

import com.netinventory.api.models.Review;
import com.netinventory.api.repositories.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    public Review saveReview(Review review) {
        return reviewRepository.save(review);
    }

    public Optional<Review> updateReview(Integer id, Review reviewDetails) {
        return reviewRepository.findById(id).map(existingReview -> {
            existingReview.setComment(reviewDetails.getComment());
            existingReview.setStatus(reviewDetails.getStatus());
            existingReview.setEquipment(reviewDetails.getEquipment());
            existingReview.setAuthor(reviewDetails.getAuthor());
            return reviewRepository.save(existingReview);
        });
    }
}
