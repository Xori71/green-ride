package com.hua.greenride.core.repository;

import com.hua.greenride.core.model.Ride;
import com.hua.greenride.core.model.RideStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Pageable;
import java.util.Collection;

public interface RideRepository extends JpaRepository<Ride, Long> {

    long countByDriverIdAndStatusIn(final long  driverId, Collection<RideStatus> statuses);
    long countByStatus(RideStatus status);
    @EntityGraph(attributePaths = "driver")
    Page<Ride> findByStatusAndAvailableSeatsGreaterThan(RideStatus status, Integer minSeats, Pageable pageable);
    Page<Ride> findByDriverId(final long driverId, Pageable pageable);
}
