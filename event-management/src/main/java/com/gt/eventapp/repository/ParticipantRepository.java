package com.gt.eventapp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gt.eventapp.Event;
import com.gt.eventapp.Participant;

public interface ParticipantRepository extends JpaRepository<Participant, Long>{
	long countByEvenement(Event event);
    List<Participant> findByEvenement(Event event);
}
