package com.anton.core.repository;

import com.anton.core.model.Market;
import com.anton.core.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MarketRepository extends JpaRepository<Market, Long> {

    List<Market> findByName(String name);
}