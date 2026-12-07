package com.app.listings.application.service;

import com.app.listings.domain.Category;
import com.app.listings.domain.entity.Listing;
import com.app.listings.domain.exception.ResourceNotFoundException;
import com.app.listings.domain.repository.ListingRepository;
import com.app.listings.domain.repository.UserRepository;
import com.app.listings.web.dto.ListingRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class ListingServiceImpl implements ListingService {

    private final ListingRepository listingRepository;
    private final UserRepository userRepository;

    public ListingServiceImpl(ListingRepository listingRepository, UserRepository userRepository) {
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Listing create(Long ownerId, ListingRequestDto dto) {
        Listing listing = Listing.newListing()
                .withTitle(dto.getTitle())
                .withDescription(dto.getDescription())
                .withPrice(dto.getPrice())
                .withCategory(dto.getCategory())
                .withCreationDate(Instant.now().truncatedTo(ChronoUnit.MICROS))
                .withActive(true)
                .withOwner(userRepository.getReferenceById(ownerId));
        return listingRepository.save(listing);
    }

    @Override
    public Listing findById(Long id, Long requestingUserId) {
        return listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Listing with id " + id + " not found"));
    }

    @Override
    public Page<Listing> list(Category category, BigDecimal maxPrice, Pageable pageable) {
        return listingRepository.search(category, maxPrice, pageable);
    }

    @Override
    public Listing update(Long id, Long requestingUserId, ListingRequestDto dto) {
        Listing listing = findById(id, requestingUserId);
        listing.withTitle(dto.getTitle())
                .withDescription(dto.getDescription())
                .withPrice(dto.getPrice())
                .withCategory(dto.getCategory());
        if (dto.getActive() != null) {
            listing.withActive(dto.getActive());
        }
        return listingRepository.save(listing);
    }

    @Override
    public void delete(Long id, Long requestingUserId) {
        Listing listing = findById(id, requestingUserId);
        listingRepository.delete(listing);
    }
}