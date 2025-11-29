package com.gt.eventapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gt.eventapp.Event;

public interface EvenementRepository extends JpaRepository<Event, Long> {
	
}
	


