package com.gt.eventapp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.gt.eventapp.Event;
import com.gt.eventapp.repository.EvenementRepository;

@Controller
@RequestMapping("/events") // préfixe pour tous les chemins
public class EvenementController {

    @Autowired
    private EvenementRepository evenementRepository;

    // Affiche la liste des événements sur /events
    @GetMapping("")
    public String listEvents(Model model) {
        List<Event> events = evenementRepository.findAll();
        model.addAttribute("events", events);
        return "events"; // template events.html
    }

    // Formulaire création nouvel événement /events/new
    @GetMapping("/new")
    public String showForm(Model model) {
        model.addAttribute("event", new Event());
        return "event-form"; // template event-form.html
    }

    // Enregistrement événement POST /events/save
    @PostMapping("/save")
    public String saveEvent(@ModelAttribute Event event) {
        evenementRepository.save(event);
        return "redirect:/events"; // redirection vers la liste
    }

    // Suppression événement DELETE /events/{id}
    @DeleteMapping("/{id}")
    public String deleteEvent(@PathVariable Long id) {
        evenementRepository.deleteById(id);
        return "redirect:/events";
    }
}
