package com.app.listings.application.service;

import com.app.listings.domain.Category;
import com.app.listings.domain.entity.Listing;
import com.app.listings.domain.exception.ResourceNotFoundException;
import com.app.listings.domain.repository.ListingRepository;
import com.app.listings.domain.repository.UserRepository;
import com.app.listings.web.dto.ListingRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@Transactional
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

    /** 404 if unknown, or hidden and the caller is not the owner. */
    @Override
    @Transactional(readOnly = true)
    public Listing findById(Long id, Long requestingUserId) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Listing with id " + id + " not found"));
        if (!listing.isActive() && !isOwner(listing, requestingUserId)) {
            throw new ResourceNotFoundException("Listing with id " + id + " not found");
        }
        return listing;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Listing> list(Category category, BigDecimal maxPrice,
                              Long requestingUserId, Pageable pageable) {
        return listingRepository.search(category, maxPrice, requestingUserId, pageable);
    }

    @Override
    public Listing update(Long id, Long requestingUserId, ListingRequestDto dto) {
        Listing listing = findById(id, requestingUserId);
        checkOwner(listing, requestingUserId);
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
        checkOwner(listing, requestingUserId);
        listingRepository.delete(listing);
    }

    private boolean isOwner(Listing listing, Long userId) {
        return userId != null && userId.equals(listing.getOwner().getId());
    }

    private void checkOwner(Listing listing, Long userId) {
        if (!isOwner(listing, userId)) {
            throw new AccessDeniedException("Only the owner can modify this listing");
        }
    }
}